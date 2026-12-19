package com.logistic.dashboard;

import java.math.BigDecimal;

public record DashboardResponse(
        BigDecimal saldoTotal,
        long saldosAtivos,
        BigDecimal entradasHoje,
        BigDecimal saidasHoje,
        long pedidosPendentes,
        long recebimentosAbertos) {
}
