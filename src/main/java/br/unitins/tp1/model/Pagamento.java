package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class Pagamento extends DefaultEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MetodoPagamento metodo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPagamento status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false, unique = true, length = 40)
    private String referencia;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime confirmadoEm;

    protected Pagamento() {
    }

    public Pagamento(MetodoPagamento metodo, BigDecimal valor, LocalDateTime criadoEm) {
        this.metodo = metodo;
        this.valor = valor;
        this.criadoEm = criadoEm;
        this.status = StatusPagamento.PENDENTE;
        this.referencia = "SIM-" + UUID.randomUUID();
    }

    public void aprovar(LocalDateTime data) {
        if (status == StatusPagamento.PENDENTE) {
            status = StatusPagamento.APROVADO;
            confirmadoEm = data;
        }
    }

    public MetodoPagamento getMetodo() {
        return metodo;
    }

    public StatusPagamento getStatus() {
        return status;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getReferencia() {
        return referencia;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getConfirmadoEm() {
        return confirmadoEm;
    }
}
