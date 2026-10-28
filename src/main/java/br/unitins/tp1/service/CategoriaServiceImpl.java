package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.repository.CategoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class CategoriaServiceImpl implements CategoriaService {

    @Inject
    CategoriaRepository repository;

    @Override
    public List<Categoria> findAll() {
        return repository.listAll();
    }

    @Override
    public Categoria findById(Long id) {

        Categoria categoria = repository.findById(id);

        if (categoria == null) {
            throw new NotFoundException("Categoria não encontrada.");
        }

        return categoria;
    }

    @Override
    @Transactional
    public Categoria create(CategoriaDTO dto) {

        Categoria categoria = new Categoria();

        categoria.setNome(dto.nome());

        repository.persist(categoria);

        return categoria;
    }

    @Override
    @Transactional
    public Categoria update(Long id, CategoriaDTO dto) {

        Categoria categoria = findById(id);

        categoria.setNome(dto.nome());

        return categoria;
    }

    @Override
    @Transactional
    public void delete(Long id) {

        Categoria categoria = findById(id);

        repository.delete(categoria);
    }
}