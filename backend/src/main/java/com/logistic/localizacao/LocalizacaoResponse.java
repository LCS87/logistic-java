package com.logistic.localizacao;

public record LocalizacaoResponse(
        Long id,
        String codigo,
        Long armazemId,
        String armazemCodigo,
        String armazemNome,
        Integer capacidade,
        boolean ativo) {

    public static LocalizacaoResponse from(Localizacao localizacao) {
        return new LocalizacaoResponse(
                localizacao.getId(),
                localizacao.getCodigo(),
                localizacao.getArmazem().getId(),
                localizacao.getArmazem().getCodigo(),
                localizacao.getArmazem().getNome(),
                localizacao.getCapacidade(),
                localizacao.isAtivo());
    }
}
