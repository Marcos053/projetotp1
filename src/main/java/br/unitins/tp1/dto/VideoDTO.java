
package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VideoDTO(

        @NotBlank(message = "A descrição deve ser informada.")
        String descricao,

        @NotBlank(message = "A URL deve ser informada.")
        String url,

        @NotNull(message = "O anúncio deve ser informado.")
        Long anuncioId

) {
}