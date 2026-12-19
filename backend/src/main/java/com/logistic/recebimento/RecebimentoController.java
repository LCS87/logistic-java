package com.logistic.recebimento;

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
@RequestMapping("/api/recebimentos")
public class RecebimentoController {

    private final RecebimentoService service;

    public RecebimentoController(RecebimentoService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<RecebimentoResumoResponse> listar(
            @RequestParam(required = false) RecebimentoStatus status,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.listar(status, pageable);
    }

    @GetMapping("/{id}")
    public RecebimentoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecebimentoResponse criar(@Valid @RequestBody RecebimentoRequest request) {
        return service.criar(request);
    }

    @PostMapping("/{id}/itens/{itemId}/conferir")
    public RecebimentoResponse conferir(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @Valid @RequestBody ConferirItemRequest request) {
        return service.conferirItem(id, itemId, request);
    }

    @PostMapping("/{id}/concluir")
    public RecebimentoResponse concluir(@PathVariable Long id) {
        return service.concluir(id);
    }

    @PostMapping("/{id}/cancelar")
    public RecebimentoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
