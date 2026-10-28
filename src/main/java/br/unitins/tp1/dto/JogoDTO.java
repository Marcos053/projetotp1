package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;

public record JogoDTO(

        @NotBlank(message = "O nome deve ser informado.")
        String nome,

        @NotBlank(message = "O gênero deve ser informado.")
        String genero,

        @NotBlank(message = "A plataforma deve ser informada.")
        String plataforma

) {
}