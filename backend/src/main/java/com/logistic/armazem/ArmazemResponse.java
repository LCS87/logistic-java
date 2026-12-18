package com.logistic.armazem;

public record ArmazemResponse(Long id, String codigo, String nome, boolean ativo) {

    public static ArmazemResponse from(Armazem armazem) {
        return new ArmazemResponse(
                armazem.getId(),
                armazem.getCodigo(),
                armazem.getNome(),
                armazem.isAtivo());
    }
}
