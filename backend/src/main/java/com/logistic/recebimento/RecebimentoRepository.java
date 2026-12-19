package com.logistic.recebimento;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

public interface RecebimentoRepository extends JpaRepository<Recebimento, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Recebimento r where r.id = :id")
    Optional<Recebimento> findByIdForUpdate(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = { "fornecedor", "armazem", "doca" })
    Page<Recebimento> findAll(Pageable pageable);

    @EntityGraph(attributePaths = { "fornecedor", "armazem", "doca" })
    Page<Recebimento> findByStatus(RecebimentoStatus status, Pageable pageable);

    long countByStatusIn(java.util.Collection<RecebimentoStatus> statuses);
}
