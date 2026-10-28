package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.dto.ListaDesejosDTO;
import br.unitins.tp1.model.ListaDesejos;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ListaDesejosRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejosServiceImpl implements ListaDesejosService {

    @Inject
    ListaDesejosRepository repository;

    @Inject
    EntityManager entityManager;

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

        Usuario usuario = entityManager.find(Usuario.class, dto.usuarioId());

        if (usuario == null) {
            throw new BadRequestException("Usuário não encontrado.");
        }

        ListaDesejos listaDesejos = new ListaDesejos();

        listaDesejos.setUsuario(usuario);
        listaDesejos.setDataCriacao(LocalDateTime.now());

        repository.persist(listaDesejos);

        return listaDesejos;
    }

    @Override
    @Transactional
    public ListaDesejos update(Long id, ListaDesejosDTO dto) {

        ListaDesejos listaDesejos = findById(id);

        Usuario usuario = entityManager.find(Usuario.class, dto.usuarioId());

        if (usuario == null) {
            throw new BadRequestException("Usuário não encontrado.");
        }

        listaDesejos.setUsuario(usuario);

        return listaDesejos;
    }

    @Override
    @Transactional
    public void delete(Long id) {

        ListaDesejos listaDesejos = findById(id);

        repository.delete(listaDesejos);
    }
}