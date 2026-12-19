package com.logistic.recebimento;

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
@Table(name = "recebimento_item")
public class RecebimentoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recebimento_id", nullable = false)
    private Recebimento recebimento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false, length = 40)
    private String lote = "";

    @Column(name = "quantidade_esperada", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantidadeEsperada;

    @Column(name = "quantidade_conferida", precision = 14, scale = 3)
    private BigDecimal quantidadeConferida;

    protected RecebimentoItem() {
    }

    RecebimentoItem(Recebimento recebimento, Produto produto, String lote, BigDecimal quantidadeEsperada) {
        this.recebimento = recebimento;
        this.produto = produto;
        this.lote = lote == null ? "" : lote;
        this.quantidadeEsperada = quantidadeEsperada;
    }

    public void conferir(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() < 0) {
            throw new BusinessException("Quantidade conferida inválida");
        }
        this.quantidadeConferida = quantidade;
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public String getLote() {
        return lote;
    }

    public BigDecimal getQuantidadeEsperada() {
        return quantidadeEsperada;
    }

    public BigDecimal getQuantidadeConferida() {
        return quantidadeConferida;
    }
}
