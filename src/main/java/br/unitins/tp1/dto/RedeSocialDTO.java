package br.unitins.tp1.dto;

import br.unitins.tp1.model.TipoRedeSocial;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RedeSocialDTO(

        @NotBlank(message = "A tag deve ser informada.")
        String tag,

        @NotBlank(message = "O tipo deve ser informado.")
        TipoRedeSocial tipo,

        @NotNull(message = "O anúncio deve ser informado.")
        Long anuncioId

) {
}