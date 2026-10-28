package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.model.Categoria;

public interface CategoriaService {

    List<Categoria> findAll();

    Categoria findById(Long id);

    Categoria create(CategoriaDTO dto);

    Categoria update(Long id, CategoriaDTO dto);

    void delete(Long id);
}