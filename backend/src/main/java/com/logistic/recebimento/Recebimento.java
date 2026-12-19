package com.logistic.recebimento;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.logistic.armazem.Armazem;
import com.logistic.localizacao.Localizacao;
import com.logistic.parceiro.Parceiro;
import com.logistic.produto.Produto;
import com.logistic.shared.BusinessException;
import com.logistic.shared.NotFoundException;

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
@Table(name = "recebimento")
public class Recebimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fornecedor_id", nullable = false)
    private Parceiro fornecedor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "armazem_id", nullable = false)
    private Armazem armazem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doca_id", nullable = false)
    private Localizacao doca;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RecebimentoStatus status = RecebimentoStatus.ABERTO;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();

    @Column(name = "concluido_em")
    private Instant concluidoEm;

    @Version
    @Column(nullable = false)
    private long versao;

    @OneToMany(mappedBy = "recebimento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecebimentoItem> itens = new ArrayList<>();

    protected Recebimento() {
    }

    public Recebimento(Parceiro fornecedor, Armazem armazem, Localizacao doca) {
        this.fornecedor = fornecedor;
        this.armazem = armazem;
        this.doca = doca;
    }

    public RecebimentoItem adicionarItem(Produto produto, String lote, BigDecimal quantidadeEsperada) {
        RecebimentoItem item = new RecebimentoItem(this, produto, lote, quantidadeEsperada);
        itens.add(item);
        return item;
    }

    public void conferirItem(Long itemId, BigDecimal quantidadeConferida) {
        if (status == RecebimentoStatus.CONCLUIDO || status == RecebimentoStatus.CANCELADO) {
            throw new BusinessException("Recebimento " + status.name().toLowerCase() + " não aceita conferência");
        }
        getItem(itemId).conferir(quantidadeConferida);
        if (status == RecebimentoStatus.ABERTO) {
            status = RecebimentoStatus.EM_CONFERENCIA;
        }
    }

    public void concluir() {
        if (status == RecebimentoStatus.CONCLUIDO) {
            throw new BusinessException("Recebimento já concluído");
        }
        if (status == RecebimentoStatus.CANCELADO) {
            throw new BusinessException("Recebimento cancelado não pode ser concluído");
        }
        boolean pendente = itens.stream().anyMatch(item -> item.getQuantidadeConferida() == null);
        if (pendente) {
            throw new BusinessException("Confira todos os itens antes de concluir o recebimento");
        }
        this.status = RecebimentoStatus.CONCLUIDO;
        this.concluidoEm = Instant.now();
    }

    public void cancelar() {
        if (status == RecebimentoStatus.CONCLUIDO) {
            throw new BusinessException("Recebimento concluído não pode ser cancelado");
        }
        if (status == RecebimentoStatus.CANCELADO) {
            throw new BusinessException("Recebimento já cancelado");
        }
        this.status = RecebimentoStatus.CANCELADO;
    }

    public RecebimentoItem getItem(Long itemId) {
        return itens.stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> NotFoundException.of("Item do recebimento", itemId));
    }

    public Long getId() {
        return id;
    }

    public Parceiro getFornecedor() {
        return fornecedor;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public Localizacao getDoca() {
        return doca;
    }

    public RecebimentoStatus getStatus() {
        return status;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getConcluidoEm() {
        return concluidoEm;
    }

    public List<RecebimentoItem> getItens() {
        return itens;
    }
}
