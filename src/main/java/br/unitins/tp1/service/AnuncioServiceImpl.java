package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.AnuncioDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.AnuncioProdutoDigital;
import br.unitins.tp1.model.AnuncioServico;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Jogo;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.StatusUsuario;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.AnuncioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AnuncioServiceImpl implements AnuncioService {

    @Inject
    AnuncioRepository repository;

    @Inject
    EntityManager entityManager;

    @Override
    public List<Anuncio> findAll(String titulo, StatusAnuncio status, Long jogoId, Long categoriaId) {
        return repository.findByFiltros(titulo, status, jogoId, categoriaId);
    }

    @Override
    public Anuncio findAtivoById(Long id) {
        Anuncio anuncio = buscarAnuncio(id);
        if (anuncio.getStatus() != StatusAnuncio.ATIVO) {
            throw new NotFoundException("Anúncio não encontrado.");
        }
        return anuncio;
    }

    @Override
    @Transactional
    public List<Anuncio> findGerenciaveis(Long usuarioId, String titulo, StatusAnuncio status,
            Long jogoId, Long categoriaId) {
        Usuario operador = buscarOperador(usuarioId);
        Long vendedorId = administrador(operador) ? null : operador.getId();
        return repository.findByFiltros(titulo, status, jogoId, categoriaId, vendedorId);
    }

    @Override
    @Transactional
    public Anuncio findGerenciavel(Long usuarioId, Long id) {
        return buscarGerenciavel(buscarOperador(usuarioId), id);
    }

    @Override
    @Transactional
    public Anuncio create(Long usuarioId, AnuncioDTO dto) {
        Usuario vendedor = buscarOperador(usuarioId);

        Anuncio anuncio = criarPorTipo(dto);
        preencher(anuncio, dto);
        anuncio.setVendedor(vendedor);
        anuncio.setStatus(StatusAnuncio.ATIVO);
        if (administrador(vendedor)) {
            vendedor.getPapeis().add(Perfil.VENDEDOR);
        }
        repository.persist(anuncio);
        return anuncio;
    }

    @Override
    @Transactional
    public Anuncio update(Long usuarioId, Long id, AnuncioDTO dto) {
        Anuncio anuncio = buscarGerenciavel(buscarOperador(usuarioId), id);
        if (!mesmoTipo(anuncio, dto)) {
            throw new BadRequestException("Não é permitido alterar o tipo do anúncio durante a atualização.");
        }

        preencher(anuncio, dto);
        return anuncio;
    }

    @Override
    @Transactional
    public void desativar(Long usuarioId, Long id) {
        Anuncio anuncio = buscarGerenciavel(buscarOperador(usuarioId), id);
        if (anuncio.getStatus() == StatusAnuncio.SUSPENSO) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Use a moderação para alterar o status de um anúncio suspenso.", List.of());
        }
        anuncio.setStatus(StatusAnuncio.INATIVO);
    }

    @Override
    @Transactional
    public void moderar(Long usuarioId, Long id, StatusAnuncio status) {
        if (!administrador(buscarOperador(usuarioId))) {
            throw new ForbiddenException();
        }
        if (status == StatusAnuncio.EXCLUIDO) {
            throw new BadRequestException("Use a exclusão para remover um anúncio.");
        }
        buscarAnuncio(id).setStatus(status);
    }

    @Override
    @Transactional
    public void delete(Long usuarioId, Long id) {
        Anuncio anuncio = buscarGerenciavel(buscarOperador(usuarioId), id);
        anuncio.setStatus(StatusAnuncio.EXCLUIDO);
    }

    private Anuncio criarPorTipo(AnuncioDTO dto) {
        if (dto.tipo() == null) {
            throw new BadRequestException("O tipo do anúncio é obrigatório.");
        }
        if (dto.tipo() == AnuncioDTO.TipoAnuncio.SERVICO) {
            return new AnuncioServico();
        }
        return new AnuncioProdutoDigital();
    }

    private boolean mesmoTipo(Anuncio anuncio, AnuncioDTO dto) {
        return (anuncio instanceof AnuncioServico && dto.tipo() == AnuncioDTO.TipoAnuncio.SERVICO)
                || (anuncio instanceof AnuncioProdutoDigital && dto.tipo() == AnuncioDTO.TipoAnuncio.PRODUTO_DIGITAL);
    }

    private void preencher(Anuncio anuncio, AnuncioDTO dto) {
        Jogo jogo = buscarJogo(dto.jogoId());
        Categoria categoria = buscarCategoria(dto.categoriaId());

        anuncio.setTitulo(dto.titulo());
        anuncio.setDescricao(dto.descricao());
        anuncio.setPrazoDuracao(dto.prazoDuracao());
        anuncio.setPreco(dto.preco());
        anuncio.setJogo(jogo);
        anuncio.setCategoria(categoria);

        if (anuncio instanceof AnuncioServico servico) {
            if (dto.prazoExecucao() == null || dto.prazoExecucao() <= 0 || dto.tipoServico() == null) {
                throw new BadRequestException("Serviço deve informar prazoExecucao e tipoServico.");
            }
            servico.setPrazoExecucao(dto.prazoExecucao());
            servico.setTipoServico(dto.tipoServico());
        }

        if (anuncio instanceof AnuncioProdutoDigital produto) {
            if (dto.tipoProduto() == null || dto.formaEntrega() == null || dto.formaEntrega().isBlank()) {
                throw new BadRequestException("Produto digital deve informar tipoProduto e formaEntrega.");
            }
            produto.setTipoProduto(dto.tipoProduto());
            produto.setFormaEntrega(dto.formaEntrega());
        }
    }

    private Usuario buscarOperador(Long id) {
        Usuario usuario = entityManager.find(Usuario.class, id);
        if (usuario == null || usuario.getStatus() != StatusUsuario.ATIVO) {
            throw new NotAuthorizedException("Bearer");
        }
        if (!administrador(usuario) && !usuario.getPapeis().contains(Perfil.VENDEDOR)) {
            throw new ForbiddenException();
        }
        return usuario;
    }

    private static boolean administrador(Usuario usuario) {
        return usuario.getPapeis().contains(Perfil.ADMINISTRADOR);
    }

    private Anuncio buscarAnuncio(Long id) {
        Anuncio anuncio = repository.findById(id);
        if (anuncio == null || anuncio.getStatus() == StatusAnuncio.EXCLUIDO) {
            throw new NotFoundException("Anúncio não encontrado.");
        }
        return anuncio;
    }

    private Anuncio buscarGerenciavel(Usuario operador, Long id) {
        Anuncio anuncio = buscarAnuncio(id);
        Usuario vendedor = anuncio.getVendedor();
        if (!administrador(operador) && (vendedor == null || !operador.getId().equals(vendedor.getId()))) {
            throw new ForbiddenException();
        }
        return anuncio;
    }

    private Jogo buscarJogo(Long id) {
        Jogo jogo = entityManager.find(Jogo.class, id);
        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado.");
        }
        return jogo;
    }

    private Categoria buscarCategoria(Long id) {
        Categoria categoria = entityManager.find(Categoria.class, id);
        if (categoria == null) {
            throw new NotFoundException("Categoria não encontrada.");
        }
        return categoria;
    }
}
