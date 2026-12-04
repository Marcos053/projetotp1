package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoBoleto.METODO)
public class PagamentoBoleto extends Pagamento {

    public static final String METODO = "BOLETO";

    protected PagamentoBoleto() {
    }

    public PagamentoBoleto(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm);
    }

    @Override
    public String getMetodo() {
        return METODO;
    }
}
