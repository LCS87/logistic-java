package com.logistic.recebimento;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecebimentoRequest(
        @NotNull(message = "Fornecedor é obrigatório")
        Long fornecedorId,

        @NotNull(message = "Armazém é obrigatório")
        Long armazemId,

        @NotNull(message = "Localização de doca é obrigatória")
        Long docaId,

        @NotEmpty(message = "Informe ao menos um item")
        List<@Valid ItemRequest> itens) {

    public record ItemRequest(
            @NotNull(message = "Produto é obrigatório")
            Long produtoId,

            @Size(max = 40, message = "Lote deve ter no máximo 40 caracteres")
            String lote,

            @NotNull(message = "Quantidade esperada é obrigatória")
            @DecimalMin(value = "0.001", message = "Quantidade deve ser maior que zero")
            @Digits(integer = 11, fraction = 3, message = "Use no máximo 3 casas decimais")
            BigDecimal quantidadeEsperada) {
    }
}
