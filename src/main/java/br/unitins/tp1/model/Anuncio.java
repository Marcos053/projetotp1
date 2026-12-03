package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Inheritance(strategy = jakarta.persistence.InheritanceType.JOINED)
@Entity
public abstract class Anuncio extends DefaultEntity {

    @Version
    private long versao;

    @NotBlank
    private String titulo;
    @NotBlank
    private String descricao;
    @NotNull
    private Date prazoDuracao;

    @Column(precision = 12, scale = 2)
    @NotNull
    private BigDecimal preco;

    @NotNull
    @Enumerated(EnumType.STRING)
    private StatusAnuncio status;

    @ManyToOne
    private Usuario vendedor;

    @ManyToOne
    private Jogo jogo;

    @ManyToOne
    private Categoria categoria;

    @OneToMany(mappedBy = "anuncio")
    private List<Publicidade> publicidades = new ArrayList<>();

    
    @OneToMany(mappedBy = "anuncio")
    private List<RedeSocial> redesSociais = new ArrayList<>();

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public StatusAnuncio getStatus() {
        return status;
    }

    public void setStatus(StatusAnuncio status) {
        this.status = status;
    }

    public Usuario getVendedor() {
        return vendedor;
    }

    public void setVendedor(Usuario vendedor) {
        this.vendedor = vendedor;
    }

    public Jogo getJogo() {
        return jogo;
    }

    public void setJogo(Jogo jogo) {
        this.jogo = jogo;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    

    public Date getPrazoDuracao() {
        return prazoDuracao;
    }

    public void setPrazoDuracao(Date prazoDuracao) {
        this.prazoDuracao = prazoDuracao;
    }

    public List<Publicidade> getPublicidades() {
        return publicidades;
    }

    public void setPublicidades(List<Publicidade> publicidades) {
        this.publicidades = publicidades;
    }

    public List<RedeSocial> getRedesSociais() {
        return redesSociais;
    }

    public void setRedesSociais(List<RedeSocial> redesSociais) {
        this.redesSociais = redesSociais;
    }
}
