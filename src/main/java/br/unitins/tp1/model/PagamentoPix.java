package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoPix.METODO)
public class PagamentoPix extends Pagamento {

    public static final String METODO = "PIX";

    protected PagamentoPix() {
    }

    public PagamentoPix(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm);
    }

    @Override
    public String getMetodo() {
        return METODO;
    }
}
