package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.PagamentoBoleto;
import br.unitins.tp1.model.PagamentoCartaoCredito;
import br.unitins.tp1.model.PagamentoCartaoDebito;
import br.unitins.tp1.model.PagamentoPix;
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
            String metodo, StatusPagamento status, BigDecimal valor, String referencia,
            LocalDateTime criadoEm, LocalDateTime confirmadoEm, boolean simulado, DetalhesPagamento detalhes) {

        private static PagamentoResumo fromEntity(Pagamento pagamento) {
            if (pagamento == null) {
                return null;
            }
            DetalhesPagamento detalhes = switch (pagamento) {
                case PagamentoPix pix ->
                    new DetalhesPix(pix.getTxid(), pix.getPixCopiaECola(), pix.getExpiraEm(), pix.getEndToEndId());
                case PagamentoBoleto boleto -> new DetalhesBoleto(boleto.getLinhaDigitavel(), boleto.getVencimento());
                case PagamentoCartaoCredito credito ->
                    new DetalhesCredito(credito.getUltimosQuatroDigitos(), credito.getBandeira(), credito.getParcelas());
                case PagamentoCartaoDebito debito ->
                    new DetalhesDebito(debito.getUltimosQuatroDigitos(), debito.getBandeira());
                default -> null;
            };
            return new PagamentoResumo(pagamento.getMetodo(), pagamento.getStatus(), pagamento.getValor(),
                    pagamento.getReferenciaSimulacao(), pagamento.getCriadoEm(), pagamento.getConfirmadoEm(),
                    true, detalhes);
        }
    }

    @Schema(anyOf = { DetalhesPix.class, DetalhesBoleto.class, DetalhesCredito.class, DetalhesDebito.class })
    public sealed interface DetalhesPagamento permits DetalhesPix, DetalhesBoleto, DetalhesCredito, DetalhesDebito {
    }

    public record DetalhesPix(String txid, String pixCopiaECola, LocalDateTime expiraEm,
            String endToEndId) implements DetalhesPagamento {
    }

    public record DetalhesBoleto(String linhaDigitavel, LocalDate vencimento) implements DetalhesPagamento {
    }

    public record DetalhesCredito(String ultimosQuatroDigitos, String bandeira,
            Integer parcelas) implements DetalhesPagamento {
    }

    public record DetalhesDebito(String ultimosQuatroDigitos, String bandeira) implements DetalhesPagamento {
    }
}
