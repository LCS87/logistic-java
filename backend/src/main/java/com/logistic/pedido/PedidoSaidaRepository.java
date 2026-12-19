package com.logistic.pedido;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface PedidoSaidaRepository extends JpaRepository<PedidoSaida, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PedidoSaida p where p.id = :id")
    Optional<PedidoSaida> findByIdForUpdate(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = "cliente")
    Page<PedidoSaida> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "cliente")
    Page<PedidoSaida> findByStatus(PedidoSaidaStatus status, Pageable pageable);

    long countByStatusIn(java.util.Collection<PedidoSaidaStatus> statuses);
}
