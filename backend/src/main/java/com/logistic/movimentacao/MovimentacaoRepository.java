package com.logistic.movimentacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long>, JpaSpecificationExecutor<Movimentacao> {

    @Override
    @EntityGraph(attributePaths = { "produto", "origem", "destino" })
    Page<Movimentacao> findAll(Specification<Movimentacao> spec, Pageable pageable);

    @Query("""
            select coalesce(sum(m.quantidade), 0) from Movimentacao m
            where m.tipo = :tipo
              and m.ocorridaEm >= :inicio
              and m.ocorridaEm < :fim
            """)
    java.math.BigDecimal somarPorTipoNoPeriodo(
            @Param("tipo") TipoMovimentacao tipo,
            @Param("inicio") java.time.Instant inicio,
            @Param("fim") java.time.Instant fim);
}
