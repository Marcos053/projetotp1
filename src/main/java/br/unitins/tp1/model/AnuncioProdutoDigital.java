package br.unitins.tp1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class AnuncioProdutoDigital extends Anuncio {

    @Enumerated(EnumType.STRING)
    private TipoProdutoDigital tipoProduto;

    private String formaEntrega;

    public TipoProdutoDigital getTipoProduto() {
        return tipoProduto;
    }

    public void setTipoProduto(TipoProdutoDigital tipoProduto) {
        this.tipoProduto = tipoProduto;
    }

    public String getFormaEntrega() {
        return formaEntrega;
    }

    public void setFormaEntrega(String formaEntrega) {
        this.formaEntrega = formaEntrega;
    }
}
