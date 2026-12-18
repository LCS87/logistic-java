package com.logistic.localizacao;

import com.logistic.armazem.Armazem;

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
@Table(name = "localizacao")
public class Localizacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "armazem_id", nullable = false)
    private Armazem armazem;

    private Integer capacidade;

    @Column(nullable = false)
    private boolean ativo = true;

    protected Localizacao() {
    }

    public Localizacao(String codigo, Armazem armazem, Integer capacidade) {
        this.codigo = codigo;
        this.armazem = armazem;
        this.capacidade = capacidade;
    }

    public void atualizar(String codigo, Armazem armazem, Integer capacidade, boolean ativo) {
        this.codigo = codigo;
        this.armazem = armazem;
        this.capacidade = capacidade;
        this.ativo = ativo;
    }

    public void inativar() {
        this.ativo = false;
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
