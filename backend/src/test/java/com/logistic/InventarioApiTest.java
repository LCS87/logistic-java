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
class InventarioApiTest {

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
    private Localizacao localizacao;

    @BeforeEach
    void setUp() {
        produto = produtoRepository.save(new Produto("SKU-INV", "Caixa INV", "UN"));
        Armazem armazem = armazemRepository.save(new Armazem("ARM-INV", "Armazém INV"));
        localizacao = localizacaoRepository.save(new Localizacao("I-01-01", armazem, 100));

        Estoque estoque = new Estoque(produto, localizacao, "L-INV");
        estoque.adicionar(new BigDecimal("10"));
        estoqueRepository.save(estoque);
    }

    @Test
    void deveAjustarParaMenosDepoisParaMaisEDepoisZerar() throws Exception {
        ajustar("7", "Contagem cíclica")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoAnterior").value(10.0))
                .andExpect(jsonPath("$.saldoNovo").value(7.0))
                .andExpect(jsonPath("$.diferenca").value(-3.0))
                .andExpect(jsonPath("$.movimentacaoId").exists());

        assertThat(estoqueRepository.findAll().getFirst().getQuantidade())
                .isEqualByComparingTo(new BigDecimal("7"));

        var movimentacao = movimentacaoRepository.findAll().getFirst();
        assertThat(movimentacao.getTipo()).isEqualTo(TipoMovimentacao.AJUSTE);
        assertThat(movimentacao.getOrigem().getCodigo()).isEqualTo("I-01-01");
        assertThat(movimentacao.getObservacao()).isEqualTo("Contagem cíclica");

        ajustar("12", "Sobra encontrada")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diferenca").value(5.0));

        assertThat(estoqueRepository.findAll().getFirst().getQuantidade())
                .isEqualByComparingTo(new BigDecimal("12"));
        assertThat(movimentacaoRepository.findAll().get(1).getDestino().getCodigo()).isEqualTo("I-01-01");

        ajustar("0", "Avaria total")
                .andExpect(status().isOk());

        assertThat(estoqueRepository.findAll()).isEmpty();
        assertThat(movimentacaoRepository.findAll()).hasSize(3);
    }

    @Test
    void ajusteSemDiferencaNaoGeraMovimentacao() throws Exception {
        ajustar("10", "Contagem sem divergência")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diferenca").value(0.0))
                .andExpect(jsonPath("$.movimentacaoId").doesNotExist());

        assertThat(movimentacaoRepository.findAll()).isEmpty();
        assertThat(estoqueRepository.findAll()).hasSize(1);
    }

    @Test
    void deveCriarSaldoInexistenteEValidarJustificativa() throws Exception {
        Localizacao outra = localizacaoRepository.save(new Localizacao("I-02-02", localizacao.getArmazem(), null));

        mvc.perform(post("/api/inventario/ajustes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"produtoId": %d, "localizacaoId": %d, "lote": "NOVO", "quantidadeContada": 5,
                         "justificativa": "Item encontrado na contagem"}
                        """.formatted(produto.getId(), outra.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoAnterior").value(0.0))
                .andExpect(jsonPath("$.saldoNovo").value(5.0));

        assertThat(estoqueRepository.findAll()).hasSize(2);

        mvc.perform(post("/api/inventario/ajustes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"produtoId": %d, "localizacaoId": %d, "quantidadeContada": 1, "justificativa": "  "}
                        """.formatted(produto.getId(), localizacao.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.justificativa").exists());
    }

    private org.springframework.test.web.servlet.ResultActions ajustar(String quantidade, String justificativa)
            throws Exception {
        return mvc.perform(post("/api/inventario/ajustes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"produtoId": %d, "localizacaoId": %d, "lote": "L-INV",
                         "quantidadeContada": %s, "justificativa": "%s"}
                        """.formatted(produto.getId(), localizacao.getId(), quantidade, justificativa)));
    }
}
