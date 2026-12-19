package com.logistic.pedido;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpedicaoRepository extends JpaRepository<Expedicao, Long> {

    Optional<Expedicao> findByPedidoId(Long pedidoId);
}
