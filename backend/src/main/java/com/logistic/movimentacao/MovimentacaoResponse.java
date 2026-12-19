package com.logistic.movimentacao;

import java.math.BigDecimal;
import java.time.Instant;

public record MovimentacaoResponse(
        Long id,
        TipoMovimentacao tipo,
        Long produtoId,
        String produtoSku,
        String produtoNome,
        Long origemId,
        String origemCodigo,
        Long destinoId,
        String destinoCodigo,
        String lote,
        BigDecimal quantidade,
        Instant ocorridaEm,
        String usuario,
        String referencia,
        String observacao) {

    public static MovimentacaoResponse from(Movimentacao movimentacao) {
        return new MovimentacaoResponse(
                movimentacao.getId(),
                movimentacao.getTipo(),
                movimentacao.getProduto().getId(),
                movimentacao.getProduto().getSku(),
                movimentacao.getProduto().getNome(),
                movimentacao.getOrigem() == null ? null : movimentacao.getOrigem().getId(),
                movimentacao.getOrigem() == null ? null : movimentacao.getOrigem().getCodigo(),
                movimentacao.getDestino() == null ? null : movimentacao.getDestino().getId(),
                movimentacao.getDestino() == null ? null : movimentacao.getDestino().getCodigo(),
                movimentacao.getLote(),
                movimentacao.getQuantidade(),
                movimentacao.getOcorridaEm(),
                movimentacao.getUsuario(),
                movimentacao.getReferencia(),
                movimentacao.getObservacao());
    }
}
