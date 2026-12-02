package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.AnuncioDTO;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.StatusAnuncio;

public interface AnuncioService {

    List<Anuncio> findAll(String titulo, StatusAnuncio status, Long jogoId, Long categoriaId);

    Anuncio findById(Long id);
    Anuncio findAtivoById(Long id);

    Anuncio create(AnuncioDTO dto);

    Anuncio update(Long id, AnuncioDTO dto);

    void delete(Long id);

    List<Anuncio> findByTitulo(String titulo);
}
