package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.Date;

import br.unitins.tp1.model.StatusAnuncio;
import br.unitins.tp1.model.TipoProdutoDigital;
import br.unitins.tp1.model.TipoServico;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnuncioDTO(

    @NotBlank
    String titulo,

    @NotNull
    Date prazoDuracao,

    @NotBlank
    String descricao,

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal preco,

    @NotNull
    StatusAnuncio status,

    @NotNull
    Long vendedorId,

    @NotNull
    Long jogoId,

    @NotNull
    Long categoriaId,

    @NotNull
    TipoAnuncio tipo,

    Integer prazoExecucao,

    TipoServico tipoServico,

    TipoProdutoDigital tipoProduto,

    String formaEntrega

) {
    public enum TipoAnuncio {
        SERVICO,
        PRODUTO_DIGITAL
    }
}
