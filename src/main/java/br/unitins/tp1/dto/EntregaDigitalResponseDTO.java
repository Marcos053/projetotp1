package br.unitins.tp1.dto;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;

public record EntregaDigitalResponseDTO(Long pedidoId, StatusPedido status, String instrucoes) {

    public static EntregaDigitalResponseDTO fromEntity(Pedido pedido) {
        return new EntregaDigitalResponseDTO(pedido.getId(), pedido.getStatus(), pedido.getInstrucoesEntrega());
    }
}
