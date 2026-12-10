package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public abstract class PagamentoCartao extends Pagamento {

    @Column(length = 4)
    private String ultimosQuatroDigitos;

    @Column(length = 30)
    private String bandeira;

    protected PagamentoCartao() {
    }

    protected PagamentoCartao(BigDecimal valor, LocalDateTime criadoEm, String ultimosQuatroDigitos, String bandeira) {
        super(valor, criadoEm);
        this.ultimosQuatroDigitos = ultimosQuatroDigitos;
        this.bandeira = bandeira;
        aprovar(criadoEm);
    }

    public String getUltimosQuatroDigitos() {
        return ultimosQuatroDigitos;
    }

    public String getBandeira() {
        return bandeira;
    }
}
