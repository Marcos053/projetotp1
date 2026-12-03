package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(indexes = @Index(name = "ix_pedido_comprador_chave", columnList = "comprador_id,chave_compra"))
public class Pedido extends DefaultEntity {

    private LocalDateTime data;

    @Column(precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private StatusPedido status;

    @ManyToOne
    private Usuario comprador;

    @ManyToOne
    private Usuario vendedor;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.PERSIST)
    private List<ItemPedido> itens = new ArrayList<>();

    @OneToOne(cascade = CascadeType.PERSIST)
    private Pagamento pagamento;

    @Column(name = "chave_compra", length = 64)
    private String chaveCompra;

    @Column(length = 2000)
    private String instrucoesEntrega;

    @OneToOne(mappedBy = "pedido")
    private Avaliacao avaliacao;

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public Usuario getComprador() {
        return comprador;
    }

    public void setComprador(Usuario comprador) {
        this.comprador = comprador;
    }

    public Usuario getVendedor() {
        return vendedor;
    }

    public void setVendedor(Usuario vendedor) {
        this.vendedor = vendedor;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

    public void setChaveCompra(String chaveCompra) {
        this.chaveCompra = chaveCompra;
    }

    public String getInstrucoesEntrega() {
        return instrucoesEntrega;
    }

    public void setInstrucoesEntrega(String instrucoesEntrega) {
        this.instrucoesEntrega = instrucoesEntrega;
    }

    public Avaliacao getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Avaliacao avaliacao) {
        this.avaliacao = avaliacao;
    }
}
