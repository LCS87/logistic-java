package com.logistic.pedido;

import java.math.BigDecimal;

import com.logistic.produto.Produto;
import com.logistic.shared.BusinessException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedido_saida_item")
public class PedidoSaidaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoSaida pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(name = "quantidade_solicitada", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantidadeSolicitada;

    @Column(name = "quantidade_separada", precision = 14, scale = 3)
    private BigDecimal quantidadeSeparada;

    protected PedidoSaidaItem() {
    }

    PedidoSaidaItem(PedidoSaida pedido, Produto produto, BigDecimal quantidadeSolicitada) {
        this.pedido = pedido;
        this.produto = produto;
        this.quantidadeSolicitada = quantidadeSolicitada;
    }

    public void separar(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() < 0) {
            throw new BusinessException("Quantidade separada inválida");
        }
        this.quantidadeSeparada = quantidade;
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public BigDecimal getQuantidadeSolicitada() {
        return quantidadeSolicitada;
    }

    public BigDecimal getQuantidadeSeparada() {
        return quantidadeSeparada;
    }
}
