package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarSenhaDTO(
        @NotBlank @Size(max = 512) String senhaAtual,
        @NotBlank @Size(min = 8, max = 72) String novaSenha) {
}
