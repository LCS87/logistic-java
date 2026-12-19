package com.logistic.inventario;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InventarioRequest(
        @NotNull(message = "Produto é obrigatório")
        Long produtoId,

        @NotNull(message = "Localização é obrigatória")
        Long localizacaoId,

        @Size(max = 40, message = "Lote deve ter no máximo 40 caracteres")
        String lote,

        @NotNull(message = "Quantidade contada é obrigatória")
        @DecimalMin(value = "0", message = "Quantidade não pode ser negativa")
        @Digits(integer = 11, fraction = 3, message = "Use no máximo 3 casas decimais")
        BigDecimal quantidadeContada,

        @NotBlank(message = "Justificativa é obrigatória")
        @Size(max = 500, message = "Justificativa deve ter no máximo 500 caracteres")
        String justificativa) {
}
