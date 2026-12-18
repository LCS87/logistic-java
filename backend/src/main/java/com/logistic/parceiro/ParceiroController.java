package com.logistic.parceiro;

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
@RequestMapping("/api/parceiros")
public class ParceiroController {

    private final ParceiroService service;

    public ParceiroController(ParceiroService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<ParceiroResponse> listar(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/{id}")
    public ParceiroResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParceiroResponse criar(@Valid @RequestBody ParceiroRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public ParceiroResponse atualizar(@PathVariable Long id, @Valid @RequestBody ParceiroRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        service.inativar(id);
    }
}
