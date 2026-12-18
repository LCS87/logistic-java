package com.logistic.localizacao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.shared.PageResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/localizacoes")
public class LocalizacaoController {

    private final LocalizacaoService service;

    public LocalizacaoController(LocalizacaoService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<LocalizacaoResponse> listar(
            @RequestParam(required = false) Long armazemId,
            @PageableDefault(size = 20, sort = "codigo") Pageable pageable) {
        return service.listar(armazemId, pageable);
    }

    @GetMapping("/{id}")
    public LocalizacaoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocalizacaoResponse criar(@Valid @RequestBody LocalizacaoRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public LocalizacaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody LocalizacaoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        service.inativar(id);
    }
}
