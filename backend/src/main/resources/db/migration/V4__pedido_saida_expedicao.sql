-- Fase 5: pedido de saída, itens e expedição.

CREATE TABLE pedido_saida (
    id          BIGSERIAL PRIMARY KEY,
    cliente_id  BIGINT      NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'CRIADO',
    criado_em   TIMESTAMPTZ NOT NULL DEFAULT now(),
    separado_em TIMESTAMPTZ,
    versao      BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES parceiro (id),
    CONSTRAINT ck_pedido_status CHECK (status IN ('CRIADO', 'EM_SEPARACAO', 'SEPARADO', 'EXPEDIDO'))
);

CREATE INDEX idx_pedido_status ON pedido_saida (status);

CREATE TABLE pedido_saida_item (
    id                    BIGSERIAL PRIMARY KEY,
    pedido_id             BIGINT        NOT NULL,
    produto_id            BIGINT        NOT NULL,
    quantidade_solicitada NUMERIC(14,3) NOT NULL,
    quantidade_separada   NUMERIC(14,3),
    CONSTRAINT fk_pedido_item_pedido FOREIGN KEY (pedido_id) REFERENCES pedido_saida (id) ON DELETE CASCADE,
    CONSTRAINT fk_pedido_item_produto FOREIGN KEY (produto_id) REFERENCES produto (id),
    CONSTRAINT ck_pedido_item_solicitada CHECK (quantidade_solicitada > 0),
    CONSTRAINT ck_pedido_item_separada CHECK (quantidade_separada IS NULL OR quantidade_separada >= 0)
);

CREATE INDEX idx_pedido_item_pedido ON pedido_saida_item (pedido_id);

CREATE TABLE expedicao (
    id             BIGSERIAL PRIMARY KEY,
    pedido_id      BIGINT       NOT NULL,
    transportadora VARCHAR(120),
    placa          VARCHAR(10),
    despachado_em  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_expedicao_pedido UNIQUE (pedido_id),
    CONSTRAINT fk_expedicao_pedido FOREIGN KEY (pedido_id) REFERENCES pedido_saida (id)
);
