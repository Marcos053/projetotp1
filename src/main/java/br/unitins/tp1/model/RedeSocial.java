package br.unitins.tp1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;


@Entity
public class RedeSocial extends DefaultEntity {

    private String tag;
    
    private TipoRedeSocial tipo;

    @ManyToOne
    private Anuncio anuncio;

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public TipoRedeSocial getTipo() {
        return tipo;
    }

    public void setTipo(TipoRedeSocial tipo) {
        this.tipo = tipo;
    }

    public Anuncio getAnuncio() {
        return anuncio;
    }

    public void setAnuncio(Anuncio anuncio) {
        this.anuncio = anuncio;
    }
}