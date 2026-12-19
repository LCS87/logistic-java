-- Fase 2: recebimento, estoque e livro-razão de movimentações.

CREATE TABLE recebimento (
    id            BIGSERIAL PRIMARY KEY,
    fornecedor_id BIGINT      NOT NULL,
    armazem_id    BIGINT      NOT NULL,
    doca_id       BIGINT      NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'ABERTO',
    criado_em     TIMESTAMPTZ NOT NULL DEFAULT now(),
    concluido_em  TIMESTAMPTZ,
    versao        BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT fk_recebimento_fornecedor FOREIGN KEY (fornecedor_id) REFERENCES parceiro (id),
    CONSTRAINT fk_recebimento_armazem FOREIGN KEY (armazem_id) REFERENCES armazem (id),
    CONSTRAINT fk_recebimento_doca FOREIGN KEY (doca_id) REFERENCES localizacao (id),
    CONSTRAINT ck_recebimento_status CHECK (status IN ('ABERTO', 'EM_CONFERENCIA', 'CONCLUIDO', 'CANCELADO'))
);

CREATE INDEX idx_recebimento_status ON recebimento (status);

CREATE TABLE recebimento_item (
    id                  BIGSERIAL PRIMARY KEY,
    recebimento_id      BIGINT        NOT NULL,
    produto_id          BIGINT        NOT NULL,
    lote                VARCHAR(40)   NOT NULL DEFAULT '',
    quantidade_esperada NUMERIC(14,3) NOT NULL,
    quantidade_conferida NUMERIC(14,3),
    CONSTRAINT fk_item_recebimento FOREIGN KEY (recebimento_id) REFERENCES recebimento (id) ON DELETE CASCADE,
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produto (id),
    CONSTRAINT ck_item_qtd_esperada CHECK (quantidade_esperada > 0),
    CONSTRAINT ck_item_qtd_conferida CHECK (quantidade_conferida IS NULL OR quantidade_conferida >= 0)
);

CREATE INDEX idx_recebimento_item_recebimento ON recebimento_item (recebimento_id);

CREATE TABLE estoque (
    id             BIGSERIAL PRIMARY KEY,
    produto_id     BIGINT        NOT NULL,
    localizacao_id BIGINT        NOT NULL,
    lote           VARCHAR(40)   NOT NULL DEFAULT '',
    quantidade     NUMERIC(14,3) NOT NULL DEFAULT 0,
    versao         BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT fk_estoque_produto FOREIGN KEY (produto_id) REFERENCES produto (id),
    CONSTRAINT fk_estoque_localizacao FOREIGN KEY (localizacao_id) REFERENCES localizacao (id),
    CONSTRAINT uk_estoque_produto_localizacao_lote UNIQUE (produto_id, localizacao_id, lote),
    CONSTRAINT ck_estoque_quantidade CHECK (quantidade >= 0)
);

CREATE TABLE movimentacao (
    id          BIGSERIAL PRIMARY KEY,
    tipo        VARCHAR(20)   NOT NULL,
    produto_id  BIGINT        NOT NULL,
    origem_id   BIGINT,
    destino_id  BIGINT,
    lote        VARCHAR(40)   NOT NULL DEFAULT '',
    quantidade  NUMERIC(14,3) NOT NULL,
    ocorrida_em TIMESTAMPTZ   NOT NULL DEFAULT now(),
    usuario     VARCHAR(80)   NOT NULL DEFAULT 'sistema',
    referencia  VARCHAR(80),
    CONSTRAINT fk_mov_produto FOREIGN KEY (produto_id) REFERENCES produto (id),
    CONSTRAINT fk_mov_origem FOREIGN KEY (origem_id) REFERENCES localizacao (id),
    CONSTRAINT fk_mov_destino FOREIGN KEY (destino_id) REFERENCES localizacao (id),
    CONSTRAINT ck_mov_tipo CHECK (tipo IN ('ENTRADA', 'ARMAZENAGEM', 'SAIDA', 'AJUSTE')),
    CONSTRAINT ck_mov_quantidade CHECK (quantidade > 0)
);

CREATE INDEX idx_mov_produto_data ON movimentacao (produto_id, ocorrida_em);
CREATE INDEX idx_mov_referencia ON movimentacao (referencia);
