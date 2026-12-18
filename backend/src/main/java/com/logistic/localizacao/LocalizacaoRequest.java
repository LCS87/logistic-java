package com.logistic.localizacao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record LocalizacaoRequest(
        @NotNull(message = "Código é obrigatório")
        @Size(max = 30, message = "Código deve ter no máximo 30 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9]+-\\d{2}-\\d{2}$", message = "Use o formato A-01-02")
        String codigo,

        @NotNull(message = "Armazém é obrigatório")
        Long armazemId,

        @Positive(message = "Capacidade deve ser positiva")
        Integer capacidade,

        Boolean ativo) {
}
