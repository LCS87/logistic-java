package com.logistic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
class DashboardApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("""
                TRUNCATE TABLE expedicao, pedido_saida_item, pedido_saida, movimentacao, estoque,
                localizacao, armazem, produto, parceiro RESTART IDENTITY CASCADE
                """);

        jdbcTemplate.execute("""
                INSERT INTO produto (sku, nome, unidade) VALUES ('SKU-DASH', 'Caixa DASH', 'UN');
                INSERT INTO parceiro (tipo, nome) VALUES ('FORNECEDOR', 'Fornecedor DASH'), ('CLIENTE', 'Cliente DASH');
                INSERT INTO armazem (codigo, nome) VALUES ('ARM-DASH', 'Armazém DASH');
                INSERT INTO localizacao (codigo, armazem_id) SELECT 'D-01-01', id FROM armazem WHERE codigo = 'ARM-DASH';
                INSERT INTO estoque (produto_id, localizacao_id, lote, quantidade)
                    SELECT p.id, l.id, '', 10 FROM produto p, localizacao l
                    WHERE p.sku = 'SKU-DASH' AND l.codigo = 'D-01-01';
                INSERT INTO movimentacao (tipo, produto_id, destino_id, lote, quantidade, ocorrida_em)
                    SELECT 'ENTRADA', p.id, l.id, '', 10, now() FROM produto p, localizacao l
                    WHERE p.sku = 'SKU-DASH' AND l.codigo = 'D-01-01';
                INSERT INTO movimentacao (tipo, produto_id, origem_id, lote, quantidade, ocorrida_em)
                    SELECT 'SAIDA', p.id, l.id, '', 3, now() FROM produto p, localizacao l
                    WHERE p.sku = 'SKU-DASH' AND l.codigo = 'D-01-01';
                INSERT INTO movimentacao (tipo, produto_id, destino_id, lote, quantidade, ocorrida_em)
                    SELECT 'ENTRADA', p.id, l.id, '', 5, now() - interval '2 days' FROM produto p, localizacao l
                    WHERE p.sku = 'SKU-DASH' AND l.codigo = 'D-01-01';
                INSERT INTO pedido_saida (cliente_id, status) SELECT id, 'CRIADO' FROM parceiro WHERE tipo = 'CLIENTE';
                INSERT INTO pedido_saida (cliente_id, status) SELECT id, 'EXPEDIDO' FROM parceiro WHERE tipo = 'CLIENTE';
                INSERT INTO recebimento (fornecedor_id, armazem_id, doca_id, status)
                    SELECT f.id, a.id, l.id, 'ABERTO' FROM parceiro f, armazem a, localizacao l
                    WHERE f.tipo = 'FORNECEDOR' AND a.codigo = 'ARM-DASH' AND l.codigo = 'D-01-01';
                """);
    }

    @Test
    void deveResumirIndicadores() throws Exception {
        mvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoTotal").value(10.0))
                .andExpect(jsonPath("$.saldosAtivos").value(1))
                .andExpect(jsonPath("$.entradasHoje").value(10.0))
                .andExpect(jsonPath("$.saidasHoje").value(3.0))
                .andExpect(jsonPath("$.pedidosPendentes").value(1))
                .andExpect(jsonPath("$.recebimentosAbertos").value(1));
    }
}
