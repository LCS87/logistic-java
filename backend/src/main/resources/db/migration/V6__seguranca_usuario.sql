-- Fase 6: usuários para autenticação JWT.

CREATE TABLE usuario (
    id     BIGSERIAL PRIMARY KEY,
    nome   VARCHAR(120) NOT NULL,
    email  VARCHAR(150) NOT NULL,
    senha  VARCHAR(100) NOT NULL,
    perfil VARCHAR(20)  NOT NULL,
    ativo  BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('ADMIN', 'OPERADOR'))
);
