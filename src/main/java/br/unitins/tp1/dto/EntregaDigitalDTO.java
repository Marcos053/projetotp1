package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EntregaDigitalDTO(
        @NotBlank @Size(max = 2000) String instrucoes,
        @NotNull Boolean concluida) {
}
