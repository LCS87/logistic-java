package com.logistic;

import static org.assertj.core.api.Assertions.assertThat;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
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
import com.logistic.parceiro.Parceiro;
import com.logistic.parceiro.ParceiroRepository;
import com.logistic.parceiro.TipoParceiro;
import com.logistic.pedido.ExpedicaoRepository;
import com.logistic.pedido.PedidoSaida;
import com.logistic.pedido.PedidoSaidaRepository;
import com.logistic.produto.Produto;
import com.logistic.produto.ProdutoRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
class PedidoSaidaApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17-alpine"));

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    ProdutoRepository produtoRepository;

    @Autowired
    ParceiroRepository parceiroRepository;

    @Autowired
    ArmazemRepository armazemRepository;

    @Autowired
    LocalizacaoRepository localizacaoRepository;

    @Autowired
    EstoqueRepository estoqueRepository;

    @Autowired
    MovimentacaoRepository movimentacaoRepository;

    @Autowired
    PedidoSaidaRepository pedidoRepository;

    @Autowired
    ExpedicaoRepository expedicaoRepository;

    private Produto produto;
    private Parceiro cliente;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("""
                TRUNCATE TABLE expedicao, pedido_saida_item, pedido_saida, movimentacao, estoque,
                localizacao, armazem, produto, parceiro RESTART IDENTITY CASCADE
                """);

        produto = produtoRepository.save(new Produto("SKU-EXP", "Caixa EXP", "UN"));
        cliente = parceiroRepository.save(new Parceiro(TipoParceiro.CLIENTE, "Cliente EXP", "999"));
        Armazem armazem = armazemRepository.save(new Armazem("ARM-EXP", "Armazém EXP"));

        Localizacao a = localizacaoRepository.save(new Localizacao("A-01-01", armazem, 100));
        Localizacao b = localizacaoRepository.save(new Localizacao("B-01-01", armazem, 100));

        Estoque saldoA = new Estoque(produto, a, "L-A");
        saldoA.adicionar(new BigDecimal("4"));
        estoqueRepository.save(saldoA);

        Estoque saldoB = new Estoque(produto, b, "L-B");
        saldoB.adicionar(new BigDecimal("6"));
        estoqueRepository.save(saldoB);
    }

    @Test
    void deveCriarSepararEExpedirComBaixaDeEstoque() throws Exception {
        mvc.perform(post("/api/pedidos-saida")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteId": %d, "itens": [{"produtoId": %d, "quantidadeSolicitada": 8}]}
                        """.formatted(cliente.getId(), produto.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CRIADO"))
                .andExpect(jsonPath("$.itens[0].quantidadeSeparada").doesNotExist());

        PedidoSaida pedido = pedidoRepository.findAll().getFirst();

        mvc.perform(post("/api/pedidos-saida/{id}/iniciar-separacao", pedido.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_SEPARACAO"));

        mvc.perform(post("/api/pedidos-saida/{id}/separar", pedido.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SEPARADO"))
                .andExpect(jsonPath("$.itens[0].quantidadeSeparada").value(8));

        var saldos = estoqueRepository.findAll();
        assertThat(saldos).hasSize(1);
        assertThat(saldos.getFirst().getQuantidade()).isEqualByComparingTo(new BigDecimal("2"));

        var movimentacoes = movimentacaoRepository.findAll();
        assertThat(movimentacoes).hasSize(2);
        assertThat(movimentacoes).allMatch(m -> m.getTipo() == TipoMovimentacao.SAIDA);
        assertThat(movimentacoes).allMatch(m -> m.getReferencia().equals("PEDIDO#" + pedido.getId()));

        mvc.perform(post("/api/pedidos-saida/{id}/expedir", pedido.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"transportadora":"Transportadora X","placa":"abc1d23"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EXPEDIDO"))
                .andExpect(jsonPath("$.expedicao.transportadora").value("Transportadora X"))
                .andExpect(jsonPath("$.expedicao.placa").value("ABC1D23"));

        assertThat(expedicaoRepository.findAll()).hasSize(1);

        mvc.perform(post("/api/pedidos-saida/{id}/separar", pedido.getId()))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(post("/api/pedidos-saida/{id}/expedir", pedido.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Só é possível expedir um pedido SEPARADO"));
    }

    @Test
    void naoDeveSepararSemSaldoESemDeixarResiduo() throws Exception {
        mvc.perform(post("/api/pedidos-saida")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteId": %d, "itens": [{"produtoId": %d, "quantidadeSolicitada": 100}]}
                        """.formatted(cliente.getId(), produto.getId())))
                .andExpect(status().isCreated());

        PedidoSaida pedido = pedidoRepository.findAll().getFirst();

        mvc.perform(post("/api/pedidos-saida/{id}/separar", pedido.getId()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Saldo insuficiente")));

        mvc.perform(get("/api/pedidos-saida/{id}", pedido.getId()))
                .andExpect(jsonPath("$.status").value("CRIADO"))
                .andExpect(jsonPath("$.itens[0].quantidadeSeparada").doesNotExist());

        BigDecimal total = estoqueRepository.findAll().stream()
                .map(Estoque::getQuantidade)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertThat(total).isEqualByComparingTo(new BigDecimal("10"));
        assertThat(movimentacaoRepository.findAll()).isEmpty();
    }

    @Test
    void deveValidarRegrasDoPedido() throws Exception {
        Parceiro fornecedor = parceiroRepository.save(
                new Parceiro(TipoParceiro.FORNECEDOR, "Fornecedor EXP", "888"));

        mvc.perform(post("/api/pedidos-saida")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteId": %d, "itens": [{"produtoId": %d, "quantidadeSolicitada": 1}]}
                        """.formatted(fornecedor.getId(), produto.getId())))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("O parceiro selecionado não é um cliente"));

        mvc.perform(post("/api/pedidos-saida")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteId": %d, "itens": []}
                        """.formatted(cliente.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.itens").exists());

        mvc.perform(post("/api/pedidos-saida")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteId": %d, "itens": [
                          {"produtoId": %d, "quantidadeSolicitada": 1},
                          {"produtoId": %d, "quantidadeSolicitada": 2}
                        ]}
                        """.formatted(cliente.getId(), produto.getId(), produto.getId())))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Produto repetido no pedido: SKU-EXP"));

        mvc.perform(post("/api/pedidos-saida")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteId": %d, "itens": [{"produtoId": %d, "quantidadeSolicitada": 1}]}
                        """.formatted(cliente.getId(), produto.getId())))
                .andExpect(status().isCreated());

        PedidoSaida pedido = pedidoRepository.findAll().getFirst();

        mvc.perform(post("/api/pedidos-saida/{id}/expedir", pedido.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Só é possível expedir um pedido SEPARADO"));
    }
}
