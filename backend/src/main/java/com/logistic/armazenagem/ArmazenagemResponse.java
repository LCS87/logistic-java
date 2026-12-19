package com.logistic.armazenagem;

import java.math.BigDecimal;

public record ArmazenagemResponse(
        Long movimentacaoId,
        String produtoSku,
        String lote,
        BigDecimal quantidade,
        String origemCodigo,
        BigDecimal saldoRestanteOrigem,
        String destinoCodigo,
        BigDecimal saldoDestino) {
}
