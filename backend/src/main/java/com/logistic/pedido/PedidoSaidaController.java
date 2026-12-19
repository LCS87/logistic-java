package com.logistic.pedido;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.shared.PageResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pedidos-saida")
public class PedidoSaidaController {

    private final PedidoSaidaService service;

    public PedidoSaidaController(PedidoSaidaService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<PedidoSaidaResumoResponse> listar(
            @RequestParam(required = false) PedidoSaidaStatus status,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.listar(status, pageable);
    }

    @GetMapping("/{id}")
    public PedidoSaidaResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoSaidaResponse criar(@Valid @RequestBody PedidoSaidaRequest request) {
        return service.criar(request);
    }

    @PostMapping("/{id}/iniciar-separacao")
    public PedidoSaidaResponse iniciarSeparacao(@PathVariable Long id) {
        return service.iniciarSeparacao(id);
    }

    @PostMapping("/{id}/separar")
    public PedidoSaidaResponse separar(@PathVariable Long id) {
        return service.separar(id);
    }

    @PostMapping("/{id}/expedir")
    public PedidoSaidaResponse expedir(@PathVariable Long id, @Valid @RequestBody ExpedicaoRequest request) {
        return service.expedir(id, request);
    }
}
