package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(PagamentoPix.METODO)
public class PagamentoPix extends Pagamento {

    public static final String METODO = "PIX";

    @Column(length = 35)
    private String txid;

    @Column(length = 512)
    private String pixCopiaECola;

    private LocalDateTime expiraEm;

    @Column(length = 44)
    private String endToEndId;

    protected PagamentoPix() {
    }

    public PagamentoPix(BigDecimal valor, LocalDateTime criadoEm) {
        super(valor, criadoEm);
        txid = UUID.randomUUID().toString().replace("-", "");
        pixCopiaECola = "PIX-SIM-" + txid;
        expiraEm = criadoEm.plusMinutes(30);
    }

    @Override
    public void aprovar(LocalDateTime data) {
        if (getStatus() == StatusPagamento.PENDENTE) {
            super.aprovar(data);
            endToEndId = "E2E-" + getReferenciaSimulacao();
        }
    }

    @Override
    public String getMetodo() {
        return METODO;
    }

    public String getTxid() {
        return txid;
    }

    public String getPixCopiaECola() {
        return pixCopiaECola;
    }

    public LocalDateTime getExpiraEm() {
        return expiraEm;
    }

    public String getEndToEndId() {
        return endToEndId;
    }
}
