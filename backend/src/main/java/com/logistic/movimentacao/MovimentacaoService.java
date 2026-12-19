package com.logistic.movimentacao;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.shared.PageResponse;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepository repository;

    public MovimentacaoService(MovimentacaoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<MovimentacaoResponse> consultar(
            Long produtoId,
            TipoMovimentacao tipo,
            Long localizacaoId,
            Instant inicio,
            Instant fim,
            Pageable pageable) {

        Specification<Movimentacao> filtro = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (produtoId != null) {
                predicates.add(cb.equal(root.get("produto").get("id"), produtoId));
            }
            if (tipo != null) {
                predicates.add(cb.equal(root.get("tipo"), tipo));
            }
            if (localizacaoId != null) {
                var origem = root.join("origem", JoinType.LEFT);
                var destino = root.join("destino", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.equal(origem.get("id"), localizacaoId),
                        cb.equal(destino.get("id"), localizacaoId)));
            }
            if (inicio != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("ocorridaEm"), inicio));
            }
            if (fim != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("ocorridaEm"), fim));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return PageResponse.from(
                repository.findAll(filtro, pageable),
                MovimentacaoResponse::from);
    }
}
