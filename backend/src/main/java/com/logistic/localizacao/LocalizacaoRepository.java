package com.logistic.localizacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import jakarta.persistence.LockModeType;

public interface LocalizacaoRepository extends JpaRepository<Localizacao, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Localizacao l where l.id = :id")
    Optional<Localizacao> findByIdForUpdate(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = "armazem")
    Page<Localizacao> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "armazem")
    Page<Localizacao> findByArmazemId(Long armazemId, Pageable pageable);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
