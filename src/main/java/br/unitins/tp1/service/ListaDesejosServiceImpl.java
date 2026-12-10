package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.dto.AnuncioCatalogoResponseDTO;
import br.unitins.tp1.dto.ListaDesejosDTO;
import br.unitins.tp1.model.ListaDesejos;
import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ListaDesejosRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejosServiceImpl implements ListaDesejosService {

    @Inject
    ListaDesejosRepository repository;

    @Inject
    EntityManager entityManager;

    @Inject
    UsuarioService usuarios;

    @Inject
    AnuncioService anuncios;

    @Override
    public List<ListaDesejos> findAll() {
        return repository.listAll();
    }

    @Override
    public ListaDesejos findById(Long id) {
        ListaDesejos listaDesejos = repository.findById(id);

        if (listaDesejos == null) {
            throw new NotFoundException("Lista de desejos não encontrada.");
        }

        return listaDesejos;
    }

    @Override
    @Transactional
    public ListaDesejos create(ListaDesejosDTO dto) {

        if (dto == null || dto.usuarioId() == null) {
            throw new BadRequestException("O usuário deve ser informado.");
        }
        Usuario usuario = entityManager.find(Usuario.class, dto.usuarioId(), LockModeType.PESSIMISTIC_WRITE);

        if (usuario == null) {
            throw new BadRequestException("Usuário não encontrado.");
        }

        if (repository.findByUsuario(usuario.getId()).isPresent()) {
            throw new BadRequestException("O usuário já possui uma lista de desejos.");
        }

        return criarLista(usuario);
    }

    @Override
    @Transactional
    public ListaDesejos update(Long id, ListaDesejosDTO dto) {

        ListaDesejos listaDesejos = findById(id);

        // A lista pertence à conta que a criou; não pode ser transferida.
        if (dto == null || !listaDesejos.getUsuario().getId().equals(dto.usuarioId())) {
            throw new BadRequestException("Não é permitido alterar o proprietário da lista de desejos.");
        }

        return listaDesejos;
    }

    @Override
    @Transactional
    public void delete(Long id) {

        ListaDesejos listaDesejos = findById(id);

        repository.delete(listaDesejos);
    }

    @Override
    @Transactional
    public List<AnuncioCatalogoResponseDTO> listarDoCliente(Long usuarioId) {
        usuarios.buscarContaAtiva(usuarioId);
        return repository.findByUsuario(usuarioId)
                .map(lista -> lista.getAnuncios().stream()
                        .filter(anuncio -> anuncio.getStatus() == StatusAnuncio.ATIVO)
                        .map(AnuncioCatalogoResponseDTO::fromEntity)
                        .toList())
                .orElseGet(List::of);
    }

    @Override
    @Transactional
    public void adicionarAoCliente(Long usuarioId, Long anuncioId) {
        Usuario usuario = bloquearConta(usuarioId);
        var anuncio = anuncios.findAtivoById(anuncioId);
        ListaDesejos lista = repository.findByUsuario(usuarioId).orElseGet(() -> criarLista(usuario));
        if (lista.getAnuncios().stream().noneMatch(item -> anuncioId.equals(item.getId()))) {
            lista.getAnuncios().add(anuncio);
        }
    }

    @Override
    @Transactional
    public void removerDoCliente(Long usuarioId, Long anuncioId) {
        bloquearConta(usuarioId);
        repository.findByUsuario(usuarioId).ifPresent(lista ->
                lista.getAnuncios().removeIf(anuncio -> anuncioId.equals(anuncio.getId())));
    }

    private ListaDesejos criarLista(Usuario usuario) {
        ListaDesejos lista = new ListaDesejos();
        lista.setUsuario(usuario);
        lista.setDataCriacao(LocalDateTime.now());
        repository.persist(lista);
        return lista;
    }

    private Usuario bloquearConta(Long usuarioId) {
        Usuario usuario = usuarios.buscarContaAtiva(usuarioId);
        entityManager.lock(usuario, LockModeType.PESSIMISTIC_WRITE);
        return usuario;
    }
}
