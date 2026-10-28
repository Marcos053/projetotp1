package br.unitins.tp1.dto;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.ListaDesejos;

public record ListaDesejosResponseDTO(
    Long id,
    LocalDateTime dataCriacao,
    Long usuarioId,
    String usuarioNome,
    List<Long> anunciosIds
) {
    public static ListaDesejosResponseDTO fromEntity(ListaDesejos listaDesejos) {
        return new ListaDesejosResponseDTO(
            listaDesejos.getId(),
            listaDesejos.getDataCriacao(),
            listaDesejos.getUsuario().getId(),
            listaDesejos.getUsuario().getNome(),
            listaDesejos.getAnuncios()
                .stream()
                .map(anuncio -> anuncio.getId())
                .toList()
        );
    }
}