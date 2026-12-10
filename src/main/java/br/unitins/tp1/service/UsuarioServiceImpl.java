package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.hibernate.exception.ConstraintViolationException;
import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EditarPerfilDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.LoginResponseDTO;
import br.unitins.tp1.dto.PerfilResponseDTO;
import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ListaDesejosRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.runtime.StartupEvent;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    private static final Logger LOG = Logger.getLogger(UsuarioServiceImpl.class);

    @Inject
    UsuarioRepository repository;

    @Inject
    ListaDesejosRepository listasDesejos;

    @Inject
    EntityManager entityManager;

    @Inject
    Validator validator;

    @ConfigProperty(name = "smallrye.jwt.new-token.lifespan")
    long duracaoToken;

    @ConfigProperty(name = "marketplace.admin.email")
    Optional<String> adminEmail;

    @ConfigProperty(name = "marketplace.admin.password")
    Optional<String> adminPassword;

    @Override
    public List<Usuario> findAll() {
        return repository.listAll();
    }

    @Override
    public Usuario findById(Long id) {
        Usuario usuario = repository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado.");
        }
        return usuario;
    }

    @Override
    @Transactional
    public Usuario create(UsuarioDTO dto) {
        return criarUsuario(dto, null, null);
    }

    @Override
    @Transactional
    public Usuario update(Long id, UsuarioDTO dto) {
        Usuario usuario = findById(id);
        String email = normalizarEmail(dto.email());
        validarEmailDisponivel(email, id);
        usuario.setNome(dto.nome().strip());
        usuario.setEmail(email);
        usuario.setSenha(Senhas.gerarHash(dto.senha()));
        usuario.limparRecuperacaoSenha();
        usuario.setStatus(dto.status());
        usuario.setPapeis(new HashSet<>(dto.papeis()));
        tratarConflitoEmail(repository::flush);
        return usuario;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Usuario usuario = entityManager.find(Usuario.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado.");
        }

        // Composição: a lista é excluída antes da conta, na mesma transação.
        // O ManyToMany não propaga a exclusão aos anúncios.
        listasDesejos.findByUsuario(id).ifPresent(listasDesejos::delete);
        listasDesejos.flush();
        repository.delete(usuario);
    }

    @Override
    @Transactional
    public PerfilResponseDTO cadastrar(CadastroSimplesDTO dto) {
        return cadastrarComprador(dto.nome(), dto.email(), dto.senha(), null, null, false);
    }

    @Override
    @Transactional
    public PerfilResponseDTO cadastrar(CadastroCompletoDTO dto) {
        return cadastrarComprador(dto.nome(), dto.email(), dto.senha(), dto.apelido().strip(), dto.telefone(),
                Boolean.TRUE.equals(dto.vendedor()));
    }

    @Override
    @Transactional
    public LoginResponseDTO autenticar(LoginDTO dto) {
        Usuario usuario = repository.findByEmail(normalizarEmail(dto.email())).orElse(null);
        String armazenada = usuario == null ? null : usuario.getSenha();
        boolean confere = Senhas.confere(dto.senha(),
                armazenada == null ? Senhas.HASH_DE_VERIFICACAO : armazenada);
        if (armazenada == null || !confere || usuario.getStatus() != StatusUsuario.ATIVO) {
            LOG.warn("Falha na autenticação de usuário.");
            throw new NotAuthorizedException("Bearer");
        }

        // As versões anteriores armazenavam a senha diretamente na mesma coluna.
        if (Senhas.podeMigrar(dto.senha(), armazenada)) {
            usuario.setSenha(Senhas.gerarHash(dto.senha()));
        }

        Set<String> papeis = usuario.getPapeis().stream().map(Perfil::name).collect(Collectors.toSet());
        String token = Jwt.subject(usuario.getId().toString()).groups(papeis).sign();
        return new LoginResponseDTO(token, "Bearer", duracaoToken);
    }

    @Override
    @Transactional
    public PerfilResponseDTO consultarPerfil(Long id) {
        return PerfilResponseDTO.fromEntity(buscarContaAtiva(id));
    }

    @Override
    @Transactional
    public PerfilResponseDTO editarPerfil(Long id, EditarPerfilDTO dto) {
        Usuario usuario = buscarContaAtiva(id);
        if (Boolean.TRUE.equals(dto.vendedor())) {
            if (dto.apelido() == null || dto.apelido().isBlank() || dto.telefone() == null) {
                throw new BadRequestException("Preencha o apelido e o telefone para habilitar o perfil de vendedor.");
            }
            usuario.getPapeis().add(Perfil.VENDEDOR);
        }
        usuario.setNome(dto.nome().strip());
        usuario.setApelido(dto.apelido() == null ? null : dto.apelido().strip());
        usuario.setTelefone(dto.telefone());
        return PerfilResponseDTO.fromEntity(usuario);
    }

    @Override
    @Transactional
    public void alterarSenha(Long id, AlterarSenhaDTO dto) {
        Usuario usuario = buscarContaAtiva(id);
        if (usuario.getSenha() == null || !Senhas.confere(dto.senhaAtual(), usuario.getSenha())) {
            throw new BadRequestException("A senha atual está incorreta.");
        }
        usuario.setSenha(Senhas.gerarHash(dto.novaSenha()));
        usuario.limparRecuperacaoSenha();
        LOG.infof("Senha alterada para o usuário %d.", id);
    }

    @Transactional
    void inicializarAdministrador(@Observes StartupEvent evento) {
        if (adminEmail.isEmpty() && adminPassword.isEmpty()) {
            return;
        }
        if (adminEmail.isEmpty() || adminPassword.isEmpty()) {
            throw new IllegalStateException("Configure o e-mail e a senha do administrador inicial em conjunto.");
        }

        String email = normalizarEmail(adminEmail.orElseThrow());
        Optional<Usuario> existente = repository.findByEmail(email);
        if (existente.isPresent()) {
            if (!existente.get().getPapeis().contains(Perfil.ADMINISTRADOR)) {
                throw new IllegalStateException("O e-mail do administrador inicial pertence a outra conta.");
            }
            return;
        }

        UsuarioDTO dto = new UsuarioDTO("Administrador", email, adminPassword.orElseThrow(),
                StatusUsuario.ATIVO, Set.of(Perfil.ADMINISTRADOR, Perfil.COMPRADOR));
        if (!validator.validate(dto).isEmpty()) {
            throw new IllegalStateException("E-mail ou senha do administrador inicial inválidos.");
        }
        criarUsuario(dto, null, null);
        LOG.info("Administrador inicial criado.");
    }

    private PerfilResponseDTO cadastrarComprador(
            String nome, String email, String senha, String apelido, String telefone, boolean vendedor) {
        Set<Perfil> papeis = vendedor ? Set.of(Perfil.COMPRADOR, Perfil.VENDEDOR) : Set.of(Perfil.COMPRADOR);
        UsuarioDTO dto = new UsuarioDTO(nome, email, senha, StatusUsuario.ATIVO, papeis);
        return PerfilResponseDTO.fromEntity(criarUsuario(dto, apelido, telefone));
    }

    private Usuario criarUsuario(UsuarioDTO dto, String apelido, String telefone) {
        String email = normalizarEmail(dto.email());
        validarEmailDisponivel(email, null);

        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome().strip());
        usuario.setEmail(email);
        usuario.setSenha(Senhas.gerarHash(dto.senha()));
        usuario.setApelido(apelido);
        usuario.setTelefone(telefone);
        usuario.setStatus(dto.status());
        usuario.setPapeis(new HashSet<>(dto.papeis()));
        usuario.setDataCadastro(LocalDateTime.now());
        tratarConflitoEmail(() -> repository.persistAndFlush(usuario));
        return usuario;
    }

    @Override
    public Usuario buscarContaAtiva(Long id) {
        Usuario usuario = repository.findById(id);
        if (usuario == null || usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new NotAuthorizedException("Bearer");
        }
        return usuario;
    }

    private void validarEmailDisponivel(String email, Long id) {
        if (repository.findByEmail(email).filter(usuario -> !Objects.equals(usuario.getId(), id)).isPresent()) {
            throw emailEmUso();
        }
    }

    private static void tratarConflitoEmail(Runnable gravacao) {
        try {
            gravacao.run();
        } catch (ConstraintViolationException falha) {
            if ("uk_usuario_email".equals(falha.getConstraintName())) {
                throw emailEmUso();
            }
            throw falha;
        }
    }

    private static BusinessValidationException emailEmUso() {
        return new BusinessValidationException(Response.Status.CONFLICT, "O e-mail já está em uso.", List.of());
    }

    static String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
