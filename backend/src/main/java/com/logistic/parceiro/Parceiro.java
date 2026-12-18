package com.logistic.parceiro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parceiro")
public class Parceiro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoParceiro tipo;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 30)
    private String documento;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Parceiro() {
    }

    public Parceiro(TipoParceiro tipo, String nome, String documento) {
        this.tipo = tipo;
        this.nome = nome;
        this.documento = documento;
    }

    public void atualizar(TipoParceiro tipo, String nome, String documento, boolean ativo) {
        this.tipo = tipo;
        this.nome = nome;
        this.documento = documento;
        this.ativo = ativo;
    }

    public void inativar() {
        this.ativo = false;
    }

    public Long getId() {
        return id;
    }

    public TipoParceiro getTipo() {
        return tipo;
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
