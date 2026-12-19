package com.logistic.armazenagem;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ArmazenagemRequest(
        @NotNull(message = "Produto é obrigatório")
        Long produtoId,

        @NotNull(message = "Localização de origem é obrigatória")
        Long origemId,

        @NotNull(message = "Localização de destino é obrigatória")
        Long destinoId,

        @Size(max = 40, message = "Lote deve ter no máximo 40 caracteres")
        String lote,

        @NotNull(message = "Quantidade é obrigatória")
        @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
        @Digits(integer = 11, fraction = 3, message = "Use no máximo 3 casas decimais")
        BigDecimal quantidade) {
}
