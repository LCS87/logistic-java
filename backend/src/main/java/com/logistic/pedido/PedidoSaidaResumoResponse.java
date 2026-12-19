package com.logistic.pedido;

import java.time.Instant;

public record PedidoSaidaResumoResponse(
        Long id,
        String clienteNome,
        PedidoSaidaStatus status,
        Instant criadoEm,
        Instant separadoEm) {

    public static PedidoSaidaResumoResponse from(PedidoSaida pedido) {
        return new PedidoSaidaResumoResponse(
                pedido.getId(),
                pedido.getCliente().getNome(),
                pedido.getStatus(),
                pedido.getCriadoEm(),
                pedido.getSeparadoEm());
    }
}
