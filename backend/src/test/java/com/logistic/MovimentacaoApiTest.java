package com.logistic;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.logistic.armazem.Armazem;
import com.logistic.armazem.ArmazemRepository;
import com.logistic.localizacao.Localizacao;
import com.logistic.localizacao.LocalizacaoRepository;
import com.logistic.movimentacao.Movimentacao;
import com.logistic.movimentacao.MovimentacaoRepository;
import com.logistic.produto.Produto;
import com.logistic.produto.ProdutoRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
@Transactional
class MovimentacaoApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));

    @Autowired
    MockMvc mvc;

    @Autowired
    ProdutoRepository produtoRepository;

    @Autowired
    ArmazemRepository armazemRepository;

    @Autowired
    LocalizacaoRepository localizacaoRepository;

    @Autowired
    MovimentacaoRepository movimentacaoRepository;

    private Produto produtoA;
    private Produto produtoB;
    private Localizacao doca;
    private Localizacao prateleira;

    @BeforeEach
    void setUp() {
        produtoA = produtoRepository.save(new Produto("SKU-MOV-A", "Caixa A", "UN"));
        produtoB = produtoRepository.save(new Produto("SKU-MOV-B", "Caixa B", "UN"));
        Armazem armazem = armazemRepository.save(new Armazem("ARM-M", "Armazém M"));
        doca = localizacaoRepository.save(new Localizacao("D-02-02", armazem, null));
        prateleira = localizacaoRepository.save(new Localizacao("B-02-02", armazem, 50));

        movimentacaoRepository.save(Movimentacao.entrada(produtoA, doca, "L-1", new BigDecimal("10"), "RECEBIMENTO#1"));
        movimentacaoRepository.save(Movimentacao.armazenagem(produtoA, doca, prateleira, "L-1", new BigDecimal("4")));
        movimentacaoRepository.save(Movimentacao.entrada(produtoB, doca, "", new BigDecimal("7"), "RECEBIMENTO#2"));
    }

    @Test
    void deveListarComPaginacao() throws Exception {
        mvc.perform(get("/api/movimentacoes").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void deveFiltrarPorProdutoTipoELocalizacao() throws Exception {
        mvc.perform(get("/api/movimentacoes").param("produtoId", produtoA.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].produtoSku").value(org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("SKU-MOV-A"))));

        mvc.perform(get("/api/movimentacoes").param("tipo", "ARMAZENAGEM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].origemCodigo").value("D-02-02"))
                .andExpect(jsonPath("$.content[0].destinoCodigo").value("B-02-02"));

        mvc.perform(get("/api/movimentacoes").param("localizacaoId", prateleira.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        mvc.perform(get("/api/movimentacoes").param("localizacaoId", doca.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)));
    }

    @Test
    void deveFiltrarPorPeriodo() throws Exception {
        Instant inicio = Instant.now().minusSeconds(60);
        Instant fim = Instant.now().plusSeconds(60);

        mvc.perform(get("/api/movimentacoes")
                .param("inicio", inicio.toString())
                .param("fim", fim.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)));

        mvc.perform(get("/api/movimentacoes").param("inicio", Instant.now().plusSeconds(3600).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }
}
