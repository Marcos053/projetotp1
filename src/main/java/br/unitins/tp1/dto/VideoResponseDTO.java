
package br.unitins.tp1.dto;

import br.unitins.tp1.model.Video;

public record VideoResponseDTO(
        Long id,
        String descricao,
        String url,
        Long anuncioId,
        String anuncioTitulo
) {

    public static VideoResponseDTO fromEntity(Video video) {
        return new VideoResponseDTO(
                video.getId(),
                video.getDescricao(),
                video.getUrl(),
                video.getAnuncio().getId(),
                video.getAnuncio().getTitulo()
        );
    }
}