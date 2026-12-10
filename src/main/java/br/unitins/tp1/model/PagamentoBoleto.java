package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoBoleto.METODO)
public class PagamentoBoleto extends Pagamento {

    public static final String METODO = "BOLETO";

    @Column(length = 64)
    private String linhaDigitavel;

    private LocalDate vencimento;

    protected PagamentoBoleto() {
    }

    public PagamentoBoleto(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm);
        linhaDigitavel = "BOLETO-" + getReferenciaSimulacao();
        vencimento = criadoEm.toLocalDate().plusDays(3);
    }

    @Override
    public String getMetodo() {
        return METODO;
    }

    public String getLinhaDigitavel() {
        return linhaDigitavel;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }
}
