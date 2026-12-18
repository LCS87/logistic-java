package com.logistic.parceiro;

public record ParceiroResponse(Long id, TipoParceiro tipo, String nome, String documento, boolean ativo) {

    public static ParceiroResponse from(Parceiro parceiro) {
        return new ParceiroResponse(
                parceiro.getId(),
                parceiro.getTipo(),
                parceiro.getNome(),
                parceiro.getDocumento(),
                parceiro.isAtivo());
    }
}
