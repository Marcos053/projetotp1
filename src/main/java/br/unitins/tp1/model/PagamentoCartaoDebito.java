package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoCartaoDebito.METODO)
public class PagamentoCartaoDebito extends PagamentoCartao {

    public static final String METODO = "CARTAO_DEBITO";

    protected PagamentoCartaoDebito() {
    }

    public PagamentoCartaoDebito(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm, "4444", "MASTERCARD");
    }

    @Override
    public String getMetodo() {
        return METODO;
    }
}
