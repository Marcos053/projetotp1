package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.MetodoPagamento;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;

public record PedidoResponseDTO(
        Long id, LocalDateTime data, BigDecimal valor, StatusPedido status,
        Long compradorId, Long vendedorId, List<Item> itens, PagamentoResumo pagamento) {

    public static PedidoResponseDTO fromEntity(Pedido pedido) {
        return new PedidoResponseDTO(
                pedido.getId(), pedido.getData(), pedido.getValor(), pedido.getStatus(),
                pedido.getComprador().getId(), pedido.getVendedor().getId(),
                pedido.getItens().stream().map(Item::fromEntity).toList(),
                PagamentoResumo.fromEntity(pedido.getPagamento()));
    }

    public record Item(Long anuncioId, String nome, int quantidade, BigDecimal precoUnitario, BigDecimal subtotal) {

        private static Item fromEntity(ItemPedido item) {
            return new Item(item.getAnuncio().getId(), item.getNomeAnuncio(), item.getQuantidade(),
                    item.getPrecoUnitario(), item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade())));
        }
    }

    public record PagamentoResumo(
            MetodoPagamento metodo, StatusPagamento status, BigDecimal valor, String referencia,
            LocalDateTime criadoEm, LocalDateTime confirmadoEm, boolean simulado) {

        private static PagamentoResumo fromEntity(Pagamento pagamento) {
            return pagamento == null ? null : new PagamentoResumo(pagamento.getMetodo(), pagamento.getStatus(),
                    pagamento.getValor(), pagamento.getReferencia(), pagamento.getCriadoEm(),
                    pagamento.getConfirmadoEm(), true);
        }
    }
}
