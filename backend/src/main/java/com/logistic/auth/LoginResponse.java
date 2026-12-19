package com.logistic.auth;

import com.logistic.usuario.Perfil;

public record LoginResponse(
        String token,
        String tipo,
        long expiresIn,
        String nome,
        Perfil perfil) {
}
