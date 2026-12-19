package com.logistic.recebimento;

import java.time.Instant;

public record RecebimentoResumoResponse(
        Long id,
        String fornecedorNome,
        String armazemCodigo,
        String docaCodigo,
        RecebimentoStatus status,
        Instant criadoEm,
        Instant concluidoEm) {

    public static RecebimentoResumoResponse from(Recebimento recebimento) {
        return new RecebimentoResumoResponse(
                recebimento.getId(),
                recebimento.getFornecedor().getNome(),
                recebimento.getArmazem().getCodigo(),
                recebimento.getDoca().getCodigo(),
                recebimento.getStatus(),
                recebimento.getCriadoEm(),
                recebimento.getConcluidoEm());
    }
}
