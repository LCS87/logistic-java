package com.logistic.parceiro;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ParceiroRequest(
        @NotNull(message = "Tipo é obrigatório")
        TipoParceiro tipo,

        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
        String nome,

        @Size(max = 30, message = "Documento deve ter no máximo 30 caracteres")
        String documento,

        Boolean ativo) {
}
