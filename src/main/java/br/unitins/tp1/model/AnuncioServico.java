package br.unitins.tp1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
public class AnuncioServico extends Anuncio {

    private Integer prazoExecucao;

    @Enumerated(EnumType.STRING)
    private TipoServico tipoServico;

    public Integer getPrazoExecucao() {
        return prazoExecucao;
    }

    public void setPrazoExecucao(Integer prazoExecucao) {
        this.prazoExecucao = prazoExecucao;
    }

    public TipoServico getTipoServico() {
        return tipoServico;
    }

    public void setTipoServico(TipoServico tipoServico) {
        this.tipoServico = tipoServico;
    }
}
