package br.unitins.tp1.dto;

import br.unitins.tp1.model.StatusAnuncio;
import jakarta.validation.constraints.NotNull;

public record ModeracaoAnuncioDTO(@NotNull StatusAnuncio status) {
}
