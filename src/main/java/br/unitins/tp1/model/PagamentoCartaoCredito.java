package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoCartaoCredito.METODO)
public class PagamentoCartaoCredito extends Pagamento {

    public static final String METODO = "CARTAO_CREDITO";

    protected PagamentoCartaoCredito() {
    }

    public PagamentoCartaoCredito(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm);
        aprovar(criadoEm);
    }

    @Override
    public String getMetodo() {
        return METODO;
    }
}
