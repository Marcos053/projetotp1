package br.unitins.tp1.dto;

import br.unitins.tp1.model.RedeSocial;
import br.unitins.tp1.model.TipoRedeSocial;

public record RedeSocialResponseDTO(
Long id,
String tag,
TipoRedeSocial tipo,
Long anuncioId,
String anuncioTitulo
) {


public static RedeSocialResponseDTO fromEntity(RedeSocial redeSocial) {
    return new RedeSocialResponseDTO(
        redeSocial.getId(),
        redeSocial.getTag(),
        redeSocial.getTipo(),
        redeSocial.getAnuncio().getId(),
        redeSocial.getAnuncio().getTitulo()
    );
}


}
