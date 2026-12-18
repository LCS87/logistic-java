package com.logistic.produto;

public record ProdutoResponse(Long id, String sku, String nome, String unidade, boolean ativo) {

    public static ProdutoResponse from(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getSku(),
                produto.getNome(),
                produto.getUnidade(),
                produto.isAtivo());
    }
}
