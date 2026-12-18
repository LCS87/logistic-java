-- Fase 1: cadastros básicos.

CREATE TABLE produto (
    id      BIGSERIAL PRIMARY KEY,
    sku     VARCHAR(50)  NOT NULL,
    nome    VARCHAR(150) NOT NULL,
    unidade VARCHAR(10)  NOT NULL,
    ativo   BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_produto_sku UNIQUE (sku)
);

CREATE TABLE parceiro (
    id        BIGSERIAL PRIMARY KEY,
    tipo      VARCHAR(20)  NOT NULL,
    nome      VARCHAR(150) NOT NULL,
    documento VARCHAR(30),
    ativo     BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_parceiro_tipo CHECK (tipo IN ('FORNECEDOR', 'CLIENTE'))
);

CREATE TABLE armazem (
    id     BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(20)  NOT NULL,
    nome   VARCHAR(150) NOT NULL,
    ativo  BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_armazem_codigo UNIQUE (codigo)
);

CREATE TABLE localizacao (
    id          BIGSERIAL PRIMARY KEY,
    codigo      VARCHAR(30) NOT NULL,
    armazem_id  BIGINT      NOT NULL,
    capacidade  INTEGER,
    ativo       BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_localizacao_codigo UNIQUE (codigo),
    CONSTRAINT fk_localizacao_armazem FOREIGN KEY (armazem_id) REFERENCES armazem (id),
    CONSTRAINT ck_localizacao_capacidade CHECK (capacidade IS NULL OR capacidade > 0)
);

CREATE INDEX idx_localizacao_armazem ON localizacao (armazem_id);
CREATE INDEX idx_parceiro_tipo ON parceiro (tipo);
