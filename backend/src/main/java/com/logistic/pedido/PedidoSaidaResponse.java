package com.logistic.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record PedidoSaidaResponse(
        Long id,
        Long clienteId,
        String clienteNome,
        PedidoSaidaStatus status,
        Instant criadoEm,
        Instant separadoEm,
        List<ItemResponse> itens,
        ExpedicaoResponse expedicao) {

    public record ItemResponse(
            Long id,
            Long produtoId,
            String produtoSku,
            String produtoNome,
            BigDecimal quantidadeSolicitada,
            BigDecimal quantidadeSeparada) {
    }

    public record ExpedicaoResponse(
            String transportadora,
            String placa,
            Instant despachadoEm) {
    }

    public static PedidoSaidaResponse from(PedidoSaida pedido, Expedicao expedicao) {
        List<ItemResponse> itens = pedido.getItens().stream()
                .map(item -> new ItemResponse(
                        item.getId(),
                        item.getProduto().getId(),
                        item.getProduto().getSku(),
                        item.getProduto().getNome(),
                        item.getQuantidadeSolicitada(),
                        item.getQuantidadeSeparada()))
                .toList();

        ExpedicaoResponse expedicaoResponse = expedicao == null
                ? null
                : new ExpedicaoResponse(
                        expedicao.getTransportadora(),
                        expedicao.getPlaca(),
                        expedicao.getDespachadoEm());

        return new PedidoSaidaResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNome(),
                pedido.getStatus(),
                pedido.getCriadoEm(),
                pedido.getSeparadoEm(),
                itens,
                expedicaoResponse);
    }
}
