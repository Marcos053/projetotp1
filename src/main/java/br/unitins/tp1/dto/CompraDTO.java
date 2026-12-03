package br.unitins.tp1.dto;

import java.util.List;

import br.unitins.tp1.model.MetodoPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CompraDTO(
        @NotEmpty List<@NotNull @Valid Item> itens,
        @NotNull MetodoPagamento metodoPagamento) {

    public record Item(@NotNull @Positive Long anuncioId, @NotNull @Positive Integer quantidade) {
    }
}
