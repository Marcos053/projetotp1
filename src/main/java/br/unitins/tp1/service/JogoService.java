package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.JogoDTO;
import br.unitins.tp1.model.Jogo;

public interface JogoService {

    List<Jogo> findAll();

    Jogo findById(Long id);

    Jogo create(JogoDTO dto);

    Jogo update(Long id, JogoDTO dto);

    void delete(Long id);
}