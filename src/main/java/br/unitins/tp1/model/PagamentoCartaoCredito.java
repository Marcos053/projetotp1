package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoCartaoCredito.METODO)
public class PagamentoCartaoCredito extends PagamentoCartao {

    public static final String METODO = "CARTAO_CREDITO";

    private Integer parcelas;

    protected PagamentoCartaoCredito() {
    }

    public PagamentoCartaoCredito(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm, "4242", "VISA");
        parcelas = 1;
    }

    @Override
    public String getMetodo() {
        return METODO;
    }

    public Integer getParcelas() {
        return parcelas;
    }
}
