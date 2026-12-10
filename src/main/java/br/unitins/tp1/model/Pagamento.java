package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "metodo", length = 255)
public abstract class Pagamento extends DefaultEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "referencia", nullable = false, unique = true, length = 40)
    private String referenciaSimulacao;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime confirmadoEm;

    protected Pagamento() {
    }

    protected Pagamento(BigDecimal valor, LocalDateTime criadoEm) {
        this.valor = valor;
        this.criadoEm = criadoEm;
        this.status = StatusPagamento.PENDENTE;
        this.referenciaSimulacao = "SIM-" + UUID.randomUUID();
    }

    public void aprovar(LocalDateTime data) {
        if (status == StatusPagamento.PENDENTE) {
            status = StatusPagamento.APROVADO;
            confirmadoEm = data;
        }
    }

    public abstract String getMetodo();

    public StatusPagamento getStatus() {
        return status;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getReferenciaSimulacao() {
        return referenciaSimulacao;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getConfirmadoEm() {
        return confirmadoEm;
    }
}
