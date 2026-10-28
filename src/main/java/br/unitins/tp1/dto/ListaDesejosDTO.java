package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;

public record ListaDesejosDTO(
    @NotNull(message = "O usuário deve ser informado.")
    Long usuarioId
) {
}