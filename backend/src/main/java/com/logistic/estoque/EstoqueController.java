package com.logistic.estoque;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.shared.PageResponse;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<EstoqueResponse> consultar(
            @RequestParam(required = false) Long produtoId,
            @RequestParam(required = false) Long localizacaoId,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.consultar(produtoId, localizacaoId, pageable);
    }
}
