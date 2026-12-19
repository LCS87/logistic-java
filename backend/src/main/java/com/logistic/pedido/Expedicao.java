package com.logistic.pedido;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "expedicao")
public class Expedicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, unique = true)
    private PedidoSaida pedido;

    @Column(length = 120)
    private String transportadora;

    @Column(length = 10)
    private String placa;

    @Column(name = "despachado_em", nullable = false)
    private Instant despachadoEm = Instant.now();

    protected Expedicao() {
    }

    public Expedicao(PedidoSaida pedido, String transportadora, String placa) {
        this.pedido = pedido;
        this.transportadora = normalizarTexto(transportadora);
        this.placa = normalizarPlaca(placa);
    }

    private String normalizarTexto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private String normalizarPlaca(String valor) {
        String texto = normalizarTexto(valor);
        return texto == null ? null : texto.toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public String getTransportadora() {
        return transportadora;
    }

    public String getPlaca() {
        return placa;
    }

    public Instant getDespachadoEm() {
        return despachadoEm;
    }
}
