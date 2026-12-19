package com.logistic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import com.logistic.movimentacao.Movimentacao;
import com.logistic.movimentacao.MovimentacaoRepository;
import com.logistic.movimentacao.TipoMovimentacao;
import com.logistic.parceiro.Parceiro;
import com.logistic.parceiro.ParceiroRepository;
import com.logistic.parceiro.TipoParceiro;
import com.logistic.produto.Produto;
import com.logistic.produto.ProdutoRepository;
import com.logistic.recebimento.Recebimento;
import com.logistic.recebimento.RecebimentoRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
@Transactional
class RecebimentoApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));

    @Autowired
    MockMvc mvc;

    @Autowired
    ProdutoRepository produtoRepository;

    @Autowired
    ParceiroRepository parceiroRepository;

    @Autowired
    ArmazemRepository armazemRepository;

    @Autowired
    LocalizacaoRepository localizacaoRepository;

    @Autowired
    RecebimentoRepository recebimentoRepository;

    @Autowired
    EstoqueRepository estoqueRepository;

    @Autowired
    MovimentacaoRepository movimentacaoRepository;

    private Produto produto;
    private Parceiro fornecedor;
    private Armazem armazem;
    private Localizacao doca;

    @BeforeEach
    void setUp() {
        produto = produtoRepository.save(new Produto("SKU-REC", "Caixa", "UN"));
        fornecedor = parceiroRepository.save(new Parceiro(TipoParceiro.FORNECEDOR, "Fornecedor Teste", "123"));
        armazem = armazemRepository.save(new Armazem("ARM-T", "Armazém Teste"));
        doca = localizacaoRepository.save(new Localizacao("DOCA-01", armazem, null));
    }

    @Test
    void deveConferirConcluirEGerarEstoqueEMovimentacao() throws Exception {
        mvc.perform(post("/api/recebimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "fornecedorId": %d,
                          "armazemId": %d,
                          "docaId": %d,
                          "itens": [
                            {"produtoId": %d, "lote": "L-1", "quantidadeEsperada": 5},
                            {"produtoId": %d, "lote": "", "quantidadeEsperada": 2.5}
                          ]
                        }
                        """.formatted(
                        fornecedor.getId(), armazem.getId(), doca.getId(), produto.getId(), produto.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTO"))
                .andExpect(jsonPath("$.itens", hasSize(2)));

        Recebimento recebimento = recebimentoRepository.findAll().getFirst();
        Long itemComLote = recebimento.getItens().get(0).getId();
        Long itemSemLote = recebimento.getItens().get(1).getId();

        mvc.perform(post("/api/recebimentos/{id}/itens/{itemId}/conferir", recebimento.getId(), itemComLote)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantidadeConferida\": 5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_CONFERENCIA"));

        mvc.perform(post("/api/recebimentos/{id}/concluir", recebimento.getId()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Confira todos os itens antes de concluir o recebimento"));

        mvc.perform(post("/api/recebimentos/{id}/itens/{itemId}/conferir", recebimento.getId(), itemSemLote)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantidadeConferida\": 2.5}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/recebimentos/{id}/concluir", recebimento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDO"))
                .andExpect(jsonPath("$.concluidoEm").exists());

        var saldos = estoqueRepository.findAll();
        assertThat(saldos).hasSize(2);
        Estoque saldoComLote = saldos.stream().filter(e -> e.getLote().equals("L-1")).findFirst().orElseThrow();
        assertThat(saldoComLote.getQuantidade()).isEqualByComparingTo(new BigDecimal("5"));
        assertThat(saldoComLote.getLocalizacao().getCodigo()).isEqualTo("DOCA-01");

        var movimentacoes = movimentacaoRepository.findAll();
        assertThat(movimentacoes).hasSize(2);
        assertThat(movimentacoes).allMatch(m -> m.getTipo() == TipoMovimentacao.ENTRADA);
        assertThat(movimentacoes).allMatch(m -> m.getReferencia().equals("RECEBIMENTO#" + recebimento.getId()));

        mvc.perform(get("/api/estoque").param("localizacaoId", doca.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].localizacaoCodigo").value("DOCA-01"));

        mvc.perform(post("/api/recebimentos/{id}/concluir", recebimento.getId()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Recebimento já concluído"));

        mvc.perform(post("/api/recebimentos/{id}/cancelar", recebimento.getId()))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void deveValidarCriacaoEStatus() throws Exception {
        mvc.perform(post("/api/recebimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fornecedorId": %d, "armazemId": %d, "docaId": %d, "itens": []}
                        """.formatted(fornecedor.getId(), armazem.getId(), doca.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.itens").exists());

        mvc.perform(post("/api/recebimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fornecedorId": 999999, "armazemId": %d, "docaId": %d,
                         "itens": [{"produtoId": %d, "quantidadeEsperada": 1}]}
                        """.formatted(armazem.getId(), doca.getId(), produto.getId())))
                .andExpect(status().isNotFound());

        Armazem outroArmazem = armazemRepository.save(new Armazem("ARM-2", "Outro armazém"));

        mvc.perform(post("/api/recebimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fornecedorId": %d, "armazemId": %d, "docaId": %d,
                         "itens": [{"produtoId": %d, "quantidadeEsperada": 1}]}
                        """.formatted(fornecedor.getId(), outroArmazem.getId(), doca.getId(), produto.getId())))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("A doca deve pertencer ao armazém selecionado"));

        Parceiro cliente = parceiroRepository.save(new Parceiro(TipoParceiro.CLIENTE, "Cliente Teste", "456"));

        mvc.perform(post("/api/recebimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fornecedorId": %d, "armazemId": %d, "docaId": %d,
                         "itens": [{"produtoId": %d, "quantidadeEsperada": 1}]}
                        """.formatted(cliente.getId(), armazem.getId(), doca.getId(), produto.getId())))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("O parceiro selecionado não é um fornecedor"));

        mvc.perform(post("/api/recebimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fornecedorId": %d, "armazemId": %d, "docaId": %d,
                         "itens": [{"produtoId": %d, "quantidadeEsperada": 1}]}
                        """.formatted(fornecedor.getId(), armazem.getId(), doca.getId(), produto.getId())))
                .andExpect(status().isCreated());

        Recebimento recebimento = recebimentoRepository.findAll().getFirst();

        mvc.perform(post("/api/recebimentos/{id}/cancelar", recebimento.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        mvc.perform(post("/api/recebimentos/{id}/itens/{itemId}/conferir",
                        recebimento.getId(), recebimento.getItens().getFirst().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"quantidadeConferida\": 1}"))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(post("/api/recebimentos/{id}/concluir", recebimento.getId()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Recebimento cancelado não pode ser concluído"));
    }
}
