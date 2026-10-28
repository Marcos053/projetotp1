
package br.unitins.tp1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;

@Inheritance(strategy = jakarta.persistence.InheritanceType.JOINED)
@Entity
public abstract class Publicidade extends DefaultEntity {

    @NotBlank
    private String descricao;

    @ManyToOne
    private Anuncio anuncio;

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Anuncio getAnuncio() {
        return anuncio;
    }

    public void setAnuncio(Anuncio anuncio) {
        this.anuncio = anuncio;
    }
}