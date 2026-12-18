package com.logistic;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.logistic.armazem.ArmazemRepository;
import com.logistic.parceiro.ParceiroRepository;
import com.logistic.produto.ProdutoRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class CadastrosApiTest {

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
    ParceiroRepository parceiroRepository;

    @Test
    void produto_deveCriarListarAtualizarEInativar() throws Exception {
        mvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku":"SKU-100","nome":"Parafuso","unidade":"UN"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("SKU-100"))
                .andExpect(jsonPath("$.ativo").value(true));

        Long id = produtoRepository.findAll().getFirst().getId();

        mvc.perform(get("/api/produtos").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.page").value(0));

        mvc.perform(put("/api/produtos/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku":"SKU-100","nome":"Parafuso sextavado","unidade":"UN","ativo":true}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Parafuso sextavado"));

        mvc.perform(delete("/api/produtos/{id}", id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/produtos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void produto_deveValidarCamposEConflitos() throws Exception {
        mvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku":"","nome":""}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.errors.sku").exists())
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.errors.unidade").exists());

        mvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku":"SKU-200","nome":"Porca","unidade":"UN"}
                        """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/produtos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"sku":"sku-200","nome":"Porca repetida","unidade":"UN"}
                        """))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(get("/api/produtos/{id}", 999_999))
                .andExpect(status().isNotFound());
    }

    @Test
    void parceiro_deveCriarAtualizarEInativar() throws Exception {
        mvc.perform(post("/api/parceiros")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"tipo":"FORNECEDOR","nome":"Fornecedor ACME","documento":"12.345.678/0001-90"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("FORNECEDOR"));

        mvc.perform(get("/api/parceiros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));

        Long id = parceiroRepository.findAll().getFirst().getId();
        mvc.perform(put("/api/parceiros/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"tipo":"CLIENTE","nome":"Cliente ACME","documento":"12.345.678/0001-90"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("CLIENTE"));

        mvc.perform(delete("/api/parceiros/{id}", id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/parceiros/{id}", id))
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void localizacao_deveExigirArmazemEValidarCodigo() throws Exception {
        mvc.perform(post("/api/armazens")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"codigo":"ARM-01","nome":"Armazém Central"}
                        """))
                .andExpect(status().isCreated());

        Long armazemId = armazemRepository.findAll().getFirst().getId();

        mvc.perform(post("/api/localizacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"codigo":"a-01-02","armazemId":%d,"capacidade":100}
                        """.formatted(armazemId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("A-01-02"))
                .andExpect(jsonPath("$.armazemId").value(armazemId));

        mvc.perform(get("/api/localizacoes").param("armazemId", armazemId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].armazemCodigo").value("ARM-01"));

        mvc.perform(post("/api/localizacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"codigo":"A102","armazemId":%d}
                        """.formatted(armazemId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.codigo").exists());

        mvc.perform(post("/api/localizacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"codigo":"A-01-02","armazemId":%d}
                        """.formatted(armazemId)))
                .andExpect(status().isUnprocessableContent());

        mvc.perform(post("/api/localizacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"codigo":"B-01-01","armazemId":999999}
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    void cors_deveLiberarOrigemDoFrontend() throws Exception {
        mvc.perform(options("/api/produtos")
                .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
    }
}
