package com.logistic.recebimento;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record ConferirItemRequest(
        @NotNull(message = "Quantidade conferida é obrigatória")
        @DecimalMin(value = "0", message = "Quantidade não pode ser negativa")
        @Digits(integer = 11, fraction = 3, message = "Use no máximo 3 casas decimais")
        BigDecimal quantidadeConferida) {
}
