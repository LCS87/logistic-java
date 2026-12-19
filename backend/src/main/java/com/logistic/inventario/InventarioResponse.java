package com.logistic.inventario;

import java.math.BigDecimal;

public record InventarioResponse(
        String produtoSku,
        String localizacaoCodigo,
        String lote,
        BigDecimal saldoAnterior,
        BigDecimal saldoNovo,
        BigDecimal diferenca,
        Long movimentacaoId) {
}
