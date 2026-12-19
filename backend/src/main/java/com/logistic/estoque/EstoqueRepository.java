package com.logistic.estoque;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface EstoqueRepository extends JpaRepository<Estoque, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select e from Estoque e
            where e.produto.id = :produtoId
              and e.localizacao.id = :localizacaoId
              and e.lote = :lote
            """)
    Optional<Estoque> buscarParaAtualizar(
            @Param("produtoId") Long produtoId,
            @Param("localizacaoId") Long localizacaoId,
            @Param("lote") String lote);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select e from Estoque e
            where e.produto.id = :produtoId
              and e.quantidade > 0
            order by e.lote, e.localizacao.id
            """)
    java.util.List<Estoque> buscarDisponiveisParaAtualizar(@Param("produtoId") Long produtoId);

    @EntityGraph(attributePaths = { "produto", "localizacao", "localizacao.armazem" })
    @Query("""
            select e from Estoque e
            where (:produtoId is null or e.produto.id = :produtoId)
              and (:localizacaoId is null or e.localizacao.id = :localizacaoId)
            """)
    Page<Estoque> buscar(
            @Param("produtoId") Long produtoId,
            @Param("localizacaoId") Long localizacaoId,
            Pageable pageable);

    @Query("select coalesce(sum(e.quantidade), 0) from Estoque e")
    java.math.BigDecimal somarQuantidades();

    @Query("select count(e) from Estoque e where e.quantidade > 0")
    long contarSaldosAtivos();
}
