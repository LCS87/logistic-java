package com.logistic.localizacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocalizacaoRepository extends JpaRepository<Localizacao, Long> {

    @Override
    @EntityGraph(attributePaths = "armazem")
    Page<Localizacao> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "armazem")
    Page<Localizacao> findByArmazemId(Long armazemId, Pageable pageable);

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
}
