package com.logistic.estoque;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.shared.PageResponse;

@Service
public class EstoqueService {

    private final EstoqueRepository repository;

    public EstoqueService(EstoqueRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<EstoqueResponse> consultar(Long produtoId, Long localizacaoId, Pageable pageable) {
        return PageResponse.from(
                repository.buscar(produtoId, localizacaoId, pageable),
                EstoqueResponse::from);
    }
}
