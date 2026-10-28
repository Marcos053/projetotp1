package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.dto.UsuarioDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    @Inject
    UsuarioRepository repository;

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

        Usuario usuario = new Usuario();

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(dto.senha());
        usuario.setStatus(dto.status());
        usuario.setPapeis(dto.papeis());
        usuario.setDataCadastro(LocalDateTime.now());

        repository.persist(usuario);

        return usuario;
    }

    @Override
    @Transactional
    public Usuario update(Long id, UsuarioDTO dto) {

        Usuario usuario = findById(id);

        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());
        usuario.setSenha(dto.senha());
        usuario.setStatus(dto.status());
        usuario.setPapeis(dto.papeis());

        return usuario;
    }

    @Override
    @Transactional
    public void delete(Long id) {

        Usuario usuario = findById(id);

        repository.delete(usuario);
    }
}