
package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.ImagemDTO;
import br.unitins.tp1.model.Imagem;

public interface ImagemService {

    List<Imagem> findAll();

    Imagem findById(Long id);

    Imagem create(ImagemDTO dto);

    Imagem update(Long id, ImagemDTO dto);

    void delete(Long id);
}