package com.logistic.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.logistic.usuario.Perfil;
import com.logistic.usuario.Usuario;
import com.logistic.usuario.UsuarioRepository;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;

    public AdminInitializer(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.admin.email}") String email,
            @Value("${app.security.admin.senha}") String senha) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }
        repository.save(new Usuario("Administrador", email, passwordEncoder.encode(senha), Perfil.ADMIN));
        log.warn("Usuário admin criado: {}. Troque a senha padrão em produção (ADMIN_PASSWORD).", email);
    }
}
