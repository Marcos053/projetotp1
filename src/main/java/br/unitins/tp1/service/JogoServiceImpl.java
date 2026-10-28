package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.JogoDTO;
import br.unitins.tp1.model.Jogo;
import br.unitins.tp1.repository.JogoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class JogoServiceImpl implements JogoService {

    @Inject
    JogoRepository repository;

    @Override
    public List<Jogo> findAll() {
        return repository.listAll();
    }

    @Override
    public Jogo findById(Long id) {
        Jogo jogo = repository.findById(id);

        if (jogo == null) {
            throw new NotFoundException("Jogo não encontrado.");
        }

        return jogo;
    }

    @Override
    @Transactional
    public Jogo create(JogoDTO dto) {

        Jogo jogo = new Jogo();

        jogo.setNome(dto.nome());
        jogo.setGenero(dto.genero());
        jogo.setPlataforma(dto.plataforma());

        repository.persist(jogo);

        return jogo;
    }

    @Override
    @Transactional
    public Jogo update(Long id, JogoDTO dto) {

        Jogo jogo = findById(id);

        jogo.setNome(dto.nome());
        jogo.setGenero(dto.genero());
        jogo.setPlataforma(dto.plataforma());

        return jogo;
    }

    @Override
    @Transactional
    public void delete(Long id) {

        Jogo jogo = findById(id);

        repository.delete(jogo);
    }
}