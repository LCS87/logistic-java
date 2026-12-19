package com.logistic.movimentacao;

import java.math.BigDecimal;
import java.time.Instant;

import com.logistic.localizacao.Localizacao;
import com.logistic.produto.Produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "movimentacao")
public class Movimentacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimentacao tipo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origem_id")
    private Localizacao origem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destino_id")
    private Localizacao destino;

    @Column(nullable = false, length = 40)
    private String lote = "";

    @Column(nullable = false, precision = 14, scale = 3)
    private BigDecimal quantidade;

    @Column(name = "ocorrida_em", nullable = false)
    private Instant ocorridaEm = Instant.now();

    @Column(nullable = false, length = 80)
    private String usuario = "sistema";

    @Column(length = 80)
    private String referencia;

    @Column(length = 500)
    private String observacao;

    protected Movimentacao() {
    }

    private Movimentacao(TipoMovimentacao tipo, Produto produto, Localizacao origem, Localizacao destino,
            String lote, BigDecimal quantidade, String referencia, String observacao) {
        this.tipo = tipo;
        this.produto = produto;
        this.origem = origem;
        this.destino = destino;
        this.lote = lote == null ? "" : lote;
        this.quantidade = quantidade;
        this.referencia = referencia;
        this.observacao = observacao;
    }

    public static Movimentacao entrada(Produto produto, Localizacao destino, String lote,
            BigDecimal quantidade, String referencia) {
        return new Movimentacao(TipoMovimentacao.ENTRADA, produto, null, destino, lote, quantidade, referencia, null);
    }

    public static Movimentacao armazenagem(Produto produto, Localizacao origem, Localizacao destino,
            String lote, BigDecimal quantidade) {
        return new Movimentacao(TipoMovimentacao.ARMAZENAGEM, produto, origem, destino, lote, quantidade, null, null);
    }

    public static Movimentacao saida(Produto produto, Localizacao origem, String lote,
            BigDecimal quantidade, String referencia) {
        return new Movimentacao(TipoMovimentacao.SAIDA, produto, origem, null, lote, quantidade, referencia, null);
    }

    public static Movimentacao ajuste(Produto produto, Localizacao origem, Localizacao destino,
            String lote, BigDecimal quantidade, String observacao) {
        return new Movimentacao(TipoMovimentacao.AJUSTE, produto, origem, destino, lote, quantidade, null, observacao);
    }

    public Long getId() {
        return id;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public Produto getProduto() {
        return produto;
    }

    public Localizacao getOrigem() {
        return origem;
    }

    public Localizacao getDestino() {
        return destino;
    }

    public String getLote() {
        return lote;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public Instant getOcorridaEm() {
        return ocorridaEm;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getObservacao() {
        return observacao;
    }
}
