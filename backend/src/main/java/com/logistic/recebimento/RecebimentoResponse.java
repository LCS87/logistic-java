package com.logistic.recebimento;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record RecebimentoResponse(
        Long id,
        Long fornecedorId,
        String fornecedorNome,
        Long armazemId,
        String armazemCodigo,
        Long docaId,
        String docaCodigo,
        RecebimentoStatus status,
        Instant criadoEm,
        Instant concluidoEm,
        List<ItemResponse> itens) {

    public record ItemResponse(
            Long id,
            Long produtoId,
            String produtoSku,
            String produtoNome,
            String lote,
            BigDecimal quantidadeEsperada,
            BigDecimal quantidadeConferida) {
    }

    public static RecebimentoResponse from(Recebimento recebimento) {
        List<ItemResponse> itens = recebimento.getItens().stream()
                .map(item -> new ItemResponse(
                        item.getId(),
                        item.getProduto().getId(),
                        item.getProduto().getSku(),
                        item.getProduto().getNome(),
                        item.getLote(),
                        item.getQuantidadeEsperada(),
                        item.getQuantidadeConferida()))
                .toList();

        return new RecebimentoResponse(
                recebimento.getId(),
                recebimento.getFornecedor().getId(),
                recebimento.getFornecedor().getNome(),
                recebimento.getArmazem().getId(),
                recebimento.getArmazem().getCodigo(),
                recebimento.getDoca().getId(),
                recebimento.getDoca().getCodigo(),
                recebimento.getStatus(),
                recebimento.getCriadoEm(),
                recebimento.getConcluidoEm(),
                itens);
    }
}
