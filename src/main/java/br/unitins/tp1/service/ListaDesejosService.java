package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.AnuncioCatalogoResponseDTO;
import br.unitins.tp1.dto.ListaDesejosDTO;
import br.unitins.tp1.model.ListaDesejos;

public interface ListaDesejosService {

    List<ListaDesejos> findAll();

    ListaDesejos findById(Long id);

    ListaDesejos create(ListaDesejosDTO dto);

    ListaDesejos update(Long id, ListaDesejosDTO dto);

    void delete(Long id);

    List<AnuncioCatalogoResponseDTO> listarDoCliente(Long usuarioId);
    void adicionarAoCliente(Long usuarioId, Long anuncioId);
    void removerDoCliente(Long usuarioId, Long anuncioId);
}
