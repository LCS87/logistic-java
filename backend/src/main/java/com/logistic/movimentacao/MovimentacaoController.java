package com.logistic.movimentacao;

import java.time.Instant;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.shared.PageResponse;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService service;

    public MovimentacaoController(MovimentacaoService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<MovimentacaoResponse> listar(
            @RequestParam(required = false) Long produtoId,
            @RequestParam(required = false) TipoMovimentacao tipo,
            @RequestParam(required = false) Long localizacaoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fim,
            @PageableDefault(size = 20, sort = "ocorridaEm", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.consultar(produtoId, tipo, localizacaoId, inicio, fim, pageable);
    }
}
