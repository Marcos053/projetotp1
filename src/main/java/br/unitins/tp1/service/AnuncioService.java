package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.AnuncioDTO;
import br.unitins.tp1.model.Anuncio;
import br.unitins.tp1.model.StatusAnuncio;

public interface AnuncioService {

    List<Anuncio> findAll(String titulo, StatusAnuncio status, Long jogoId, Long categoriaId);

    Anuncio findAtivoById(Long id);

    List<Anuncio> findGerenciaveis(Long usuarioId, String titulo, StatusAnuncio status, Long jogoId, Long categoriaId);
    Anuncio findGerenciavel(Long usuarioId, Long id);
    Anuncio create(Long usuarioId, AnuncioDTO dto);
    Anuncio update(Long usuarioId, Long id, AnuncioDTO dto);
    void desativar(Long usuarioId, Long id);
    void moderar(Long usuarioId, Long id, StatusAnuncio status);
    void delete(Long usuarioId, Long id);
}
