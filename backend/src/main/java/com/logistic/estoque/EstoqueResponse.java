package com.logistic.estoque;

import java.math.BigDecimal;

public record EstoqueResponse(
        Long id,
        Long produtoId,
        String produtoSku,
        String produtoNome,
        Long localizacaoId,
        String localizacaoCodigo,
        String armazemCodigo,
        String lote,
        BigDecimal quantidade) {

    public static EstoqueResponse from(Estoque estoque) {
        return new EstoqueResponse(
                estoque.getId(),
                estoque.getProduto().getId(),
                estoque.getProduto().getSku(),
                estoque.getProduto().getNome(),
                estoque.getLocalizacao().getId(),
                estoque.getLocalizacao().getCodigo(),
                estoque.getLocalizacao().getArmazem().getCodigo(),
                estoque.getLote(),
                estoque.getQuantidade());
    }
}
