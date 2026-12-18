package com.logistic.armazem;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.shared.PageResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/armazens")
public class ArmazemController {

    private final ArmazemService service;

    public ArmazemController(ArmazemService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<ArmazemResponse> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/{id}")
    public ArmazemResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArmazemResponse criar(@Valid @RequestBody ArmazemRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public ArmazemResponse atualizar(@PathVariable Long id, @Valid @RequestBody ArmazemRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        service.inativar(id);
    }
}
