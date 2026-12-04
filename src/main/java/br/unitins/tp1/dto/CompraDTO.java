package br.unitins.tp1.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import br.unitins.tp1.model.PagamentoBoleto;
import br.unitins.tp1.model.PagamentoCartaoCredito;
import br.unitins.tp1.model.PagamentoCartaoDebito;
import br.unitins.tp1.model.PagamentoPix;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CompraDTO(
        @NotEmpty List<@NotNull @Valid Item> itens,
        @NotBlank
        @Schema(example = PagamentoPix.METODO, enumeration = {
                PagamentoPix.METODO, PagamentoBoleto.METODO, PagamentoCartaoCredito.METODO, PagamentoCartaoDebito.METODO
        })
        String metodoPagamento) {

    public record Item(@NotNull @Positive Long anuncioId, @NotNull @Positive Integer quantidade) {
    }
}
