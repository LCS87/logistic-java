package com.logistic.pedido;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.logistic.parceiro.Parceiro;
import com.logistic.produto.Produto;
import com.logistic.shared.BusinessException;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "pedido_saida")
public class PedidoSaida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Parceiro cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PedidoSaidaStatus status = PedidoSaidaStatus.CRIADO;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();

    @Column(name = "separado_em")
    private Instant separadoEm;

    @Version
    @Column(nullable = false)
    private long versao;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoSaidaItem> itens = new ArrayList<>();

    protected PedidoSaida() {
    }

    public PedidoSaida(Parceiro cliente) {
        this.cliente = cliente;
    }

    public PedidoSaidaItem adicionarItem(Produto produto, BigDecimal quantidadeSolicitada) {
        PedidoSaidaItem item = new PedidoSaidaItem(this, produto, quantidadeSolicitada);
        itens.add(item);
        return item;
    }

    public void iniciarSeparacao() {
        if (status != PedidoSaidaStatus.CRIADO) {
            throw new BusinessException("A separação só pode ser iniciada com o pedido CRIADO");
        }
        this.status = PedidoSaidaStatus.EM_SEPARACAO;
    }

    public void separar() {
        if (status == PedidoSaidaStatus.SEPARADO) {
            throw new BusinessException("Pedido já separado");
        }
        if (status == PedidoSaidaStatus.EXPEDIDO) {
            throw new BusinessException("Pedido já expedido");
        }
        boolean pendente = itens.stream().anyMatch(item -> item.getQuantidadeSeparada() == null);
        if (pendente) {
            throw new BusinessException("Separe todos os itens antes de finalizar");
        }
        this.status = PedidoSaidaStatus.SEPARADO;
        this.separadoEm = Instant.now();
    }

    public void expedir() {
        if (status != PedidoSaidaStatus.SEPARADO) {
            throw new BusinessException("Só é possível expedir um pedido SEPARADO");
        }
        this.status = PedidoSaidaStatus.EXPEDIDO;
    }

    public Long getId() {
        return id;
    }

    public Parceiro getCliente() {
        return cliente;
    }

    public PedidoSaidaStatus getStatus() {
        return status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getSeparadoEm() {
        return separadoEm;
    }

    public List<PedidoSaidaItem> getItens() {
        return itens;
    }
}
