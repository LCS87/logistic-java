package com.logistic.auth;

import com.logistic.usuario.Perfil;

public record UsuarioResponse(String email, String nome, Perfil perfil) {
}
