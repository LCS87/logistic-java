package com.logistic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.logistic.armazem.Armazem;
import com.logistic.armazem.ArmazemRepository;
import com.logistic.estoque.Estoque;
import com.logistic.estoque.EstoqueRepository;
import com.logistic.localizacao.Localizacao;
import com.logistic.localizacao.LocalizacaoRepository;
import com.logistic.movimentacao.MovimentacaoRepository;
import com.logistic.movimentacao.TipoMovimentacao;
import com.logistic.produto.Produto;
import com.logistic.produto.ProdutoRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
@Transactional
class ArmazenagemApiTest {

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
    EstoqueRepository estoqueRepository;

    @Autowired
    MovimentacaoRepository movimentacaoRepository;

    private Produto produto;
    private Localizacao doca;
    private Localizacao prateleira;

    @BeforeEach
    void setUp() {
        produto = produtoRepository.save(new Produto("SKU-ARM", "Caixa", "UN"));
        Armazem armazem = armazemRepository.save(new Armazem("ARM-A", "Armazém A"));
        doca = localizacaoRepository.save(new Localizacao("D-01-01", armazem, null));
        prateleira = localizacaoRepository.save(new Localizacao("A-01-01", armazem, 100));

        Estoque estoque = new Estoque(produto, doca, "L-1");
        estoque.adicionar(new BigDecimal("10"));
        estoqueRepository.save(estoque);
    }

    @Test
    void deveMoverParcialmenteEDepoisZerarAOrigem() throws Exception {
        mover("4")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtoSku").value("SKU-ARM"))
                .andExpect(jsonPath("$.origemCodigo").value("D-01-01"))
                .andExpect(jsonPath("$.destinoCodigo").value("A-01-01"));

        Estoque origem = saldoNaLocalizacao("D-01-01");
        Estoque destino = saldoNaLocalizacao("A-01-01");
        assertThat(origem.getQuantidade()).isEqualByComparingTo(new BigDecimal("6"));
        assertThat(destino.getQuantidade()).isEqualByComparingTo(new BigDecimal("4"));

        mover("6").andExpect(status().isOk());

        assertThat(estoqueRepository.findAll()).hasSize(1);
        assertThat(saldoNaLocalizacao("A-01-01").getQuantidade()).isEqualByComparingTo(new BigDecimal("10"));

        var movimentacoes = movimentacaoRepository.findAll();
        assertThat(movimentacoes).hasSize(2);
        assertThat(movimentacoes).allMatch(m -> m.getTipo() == TipoMovimentacao.ARMAZENAGEM);
        assertThat(movimentacoes).allMatch(m -> m.getOrigem().getCodigo().equals("D-01-01"));
        assertThat(movimentacoes).allMatch(m -> m.getDestino().getCodigo().equals("A-01-01"));
    }

    @Test
    void naoDeveMoverMaisQueOSaldo() throws Exception {
        mover("11")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Saldo insuficiente")));

        assertThat(saldoNaLocalizacao("D-01-01").getQuantidade()).isEqualByComparingTo(new BigDecimal("10"));
        assertThat(movimentacaoRepository.findAll()).isEmpty();
    }

    @Test
    void naoDeveMoverParaAMesmaLocalizacao() throws Exception {
        mvc.perform(post("/api/armazenagem")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"produtoId": %d, "origemId": %d, "destinoId": %d, "lote": "L-1", "quantidade": 1}
                        """.formatted(produto.getId(), doca.getId(), doca.getId())))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Origem e destino devem ser diferentes"));
    }

    @Test
    void naoDeveMoverLoteInexistente() throws Exception {
        mvc.perform(post("/api/armazenagem")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"produtoId": %d, "origemId": %d, "destinoId": %d, "lote": "OUTRO", "quantidade": 1}
                        """.formatted(produto.getId(), doca.getId(), prateleira.getId())))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Não há saldo")));
    }

    private org.springframework.test.web.servlet.ResultActions mover(String quantidade) throws Exception {
        return mvc.perform(post("/api/armazenagem")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"produtoId": %d, "origemId": %d, "destinoId": %d, "lote": "L-1", "quantidade": %s}
                        """.formatted(produto.getId(), doca.getId(), prateleira.getId(), quantidade)));
    }

    private Estoque saldoNaLocalizacao(String codigo) {
        return estoqueRepository.findAll().stream()
                .filter(estoque -> estoque.getLocalizacao().getCodigo().equals(codigo))
                .findFirst()
                .orElseThrow();
    }
}
