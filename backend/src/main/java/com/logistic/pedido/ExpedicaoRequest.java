package com.logistic.pedido;

import jakarta.validation.constraints.Size;

public record ExpedicaoRequest(
        @Size(max = 120, message = "Transportadora deve ter no máximo 120 caracteres")
        String transportadora,

        @Size(max = 10, message = "Placa deve ter no máximo 10 caracteres")
        String placa) {
}
