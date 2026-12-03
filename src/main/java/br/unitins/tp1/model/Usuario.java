package br.unitins.tp1.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_usuario_email", columnNames = "email"))
public class Usuario extends DefaultEntity {

    private String nome;
    private String email;
    private String senha;

    @Column(length = 64, unique = true)
    private String recuperacaoSenhaHash;

    private Instant recuperacaoSenhaExpiraEm;

    @Column(length = 40)
    private String apelido;

    @Column(length = 16)
    private String telefone;

    @Version
    private long versao;

    @Enumerated(EnumType.STRING)
    private StatusUsuario status;

    private LocalDateTime dataCadastro;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @Column(name = "perfil")
    private Set<Perfil> papeis = new HashSet<>();

    @ManyToMany
    private Set<Permissao> permissoes = new HashSet<>();

    @OneToMany(mappedBy = "vendedor")
    private Set<Anuncio> anuncios = new HashSet<>();

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Instant getRecuperacaoSenhaExpiraEm() {
        return recuperacaoSenhaExpiraEm;
    }

    public void definirRecuperacaoSenha(String hash, Instant expiraEm) {
        this.recuperacaoSenhaHash = hash;
        this.recuperacaoSenhaExpiraEm = expiraEm;
    }

    public void limparRecuperacaoSenha() {
        definirRecuperacaoSenha(null, null);
    }

    public String getApelido() {
        return apelido;
    }

    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public StatusUsuario getStatus() {
        return status;
    }

    public void setStatus(StatusUsuario status) {
        this.status = status;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public Set<Perfil> getPapeis() {
        return papeis;
    }

    public void setPapeis(Set<Perfil> papeis) {
        this.papeis = papeis;
    }

    public Set<Permissao> getPermissoes() {
        return permissoes;
    }

    public void setPermissoes(Set<Permissao> permissoes) {
        this.permissoes = permissoes;
    }

    public Set<Anuncio> getAnuncios() {
        return anuncios;
    }

    public void setAnuncios(Set<Anuncio> anuncios) {
        this.anuncios = anuncios;
    }
}
