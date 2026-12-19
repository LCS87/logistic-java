package com.logistic.armazenagem;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/armazenagem")
public class ArmazenagemController {

    private final ArmazenagemService service;

    public ArmazenagemController(ArmazenagemService service) {
        this.service = service;
    }

    @PostMapping
    public ArmazenagemResponse mover(@Valid @RequestBody ArmazenagemRequest request) {
        return service.mover(request);
    }
}
