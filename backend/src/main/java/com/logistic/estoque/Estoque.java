package com.logistic.estoque;

import java.math.BigDecimal;

import com.logistic.localizacao.Localizacao;
import com.logistic.produto.Produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(name = "estoque", uniqueConstraints = @UniqueConstraint(
        name = "uk_estoque_produto_localizacao_lote",
        columnNames = { "produto_id", "localizacao_id", "lote" }))
public class Estoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "localizacao_id", nullable = false)
    private Localizacao localizacao;

    @Column(nullable = false, length = 40)
    private String lote = "";

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal quantidade = BigDecimal.ZERO;

    @Version
    @Column(nullable = false)
    private long versao;

    protected Estoque() {
    }

    public Estoque(Produto produto, Localizacao localizacao, String lote) {
        this.produto = produto;
        this.localizacao = localizacao;
        this.lote = lote == null ? "" : lote;
    }

    public void adicionar(BigDecimal quantidade) {
        this.quantidade = this.quantidade.add(quantidade);
    }

    public void remover(BigDecimal quantidade) {
        BigDecimal novoSaldo = this.quantidade.subtract(quantidade);
        if (novoSaldo.signum() < 0) {
            throw new IllegalStateException("Saldo insuficiente na localização " + localizacao.getCodigo());
        }
        this.quantidade = novoSaldo;
    }

    public Long getId() {
        return id;
    }

    public Produto getProduto() {
        return produto;
    }

    public Localizacao getLocalizacao() {
        return localizacao;
    }

    public String getLote() {
        return lote;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }
}
