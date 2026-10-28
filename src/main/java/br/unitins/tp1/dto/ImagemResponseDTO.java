
package br.unitins.tp1.dto;

import br.unitins.tp1.model.Imagem;

public record ImagemResponseDTO(
        Long id,
        String descricao,
        String url,
        Long anuncioId,
        String anuncioTitulo
) {

    public static ImagemResponseDTO fromEntity(Imagem imagem) {
        return new ImagemResponseDTO(
                imagem.getId(),
                imagem.getDescricao(),
                imagem.getUrl(),
                imagem.getAnuncio().getId(),
                imagem.getAnuncio().getTitulo()
        );
    }
}