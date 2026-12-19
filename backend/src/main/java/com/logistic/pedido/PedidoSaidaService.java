package com.logistic.pedido;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.estoque.Estoque;
import com.logistic.estoque.EstoqueRepository;
import com.logistic.movimentacao.Movimentacao;
import com.logistic.movimentacao.MovimentacaoRepository;
import com.logistic.parceiro.Parceiro;
import com.logistic.parceiro.ParceiroRepository;
import com.logistic.parceiro.TipoParceiro;
import com.logistic.produto.Produto;
import com.logistic.produto.ProdutoRepository;
import com.logistic.shared.BusinessException;
import com.logistic.shared.NotFoundException;
import com.logistic.shared.PageResponse;

@Service
public class PedidoSaidaService {

    private final PedidoSaidaRepository pedidoRepository;
    private final ExpedicaoRepository expedicaoRepository;
    private final ParceiroRepository parceiroRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public PedidoSaidaService(
            PedidoSaidaRepository pedidoRepository,
            ExpedicaoRepository expedicaoRepository,
            ParceiroRepository parceiroRepository,
            ProdutoRepository produtoRepository,
            EstoqueRepository estoqueRepository,
            MovimentacaoRepository movimentacaoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.expedicaoRepository = expedicaoRepository;
        this.parceiroRepository = parceiroRepository;
        this.produtoRepository = produtoRepository;
        this.estoqueRepository = estoqueRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<PedidoSaidaResumoResponse> listar(PedidoSaidaStatus status, Pageable pageable) {
        var page = status == null
                ? pedidoRepository.findAll(pageable)
                : pedidoRepository.findByStatus(status, pageable);
        return PageResponse.from(page, PedidoSaidaResumoResponse::from);
    }

    @Transactional(readOnly = true)
    public PedidoSaidaResponse buscar(Long id) {
        PedidoSaida pedido = findById(id);
        Expedicao expedicao = expedicaoRepository.findByPedidoId(id).orElse(null);
        return PedidoSaidaResponse.from(pedido, expedicao);
    }

    @Transactional
    public PedidoSaidaResponse criar(PedidoSaidaRequest request) {
        Parceiro cliente = parceiroRepository.findById(request.clienteId())
                .orElseThrow(() -> NotFoundException.of("Cliente", request.clienteId()));
        if (cliente.getTipo() != TipoParceiro.CLIENTE) {
            throw new BusinessException("O parceiro selecionado não é um cliente");
        }
        if (!cliente.isAtivo()) {
            throw new BusinessException("O cliente está inativo");
        }

        PedidoSaida pedido = new PedidoSaida(cliente);
        Set<Long> produtos = new HashSet<>();
        for (PedidoSaidaRequest.ItemRequest itemRequest : request.itens()) {
            Produto produto = produtoRepository.findById(itemRequest.produtoId())
                    .orElseThrow(() -> NotFoundException.of("Produto", itemRequest.produtoId()));
            if (!produto.isAtivo()) {
                throw new BusinessException("Produto inativo: " + produto.getSku());
            }
            if (!produtos.add(produto.getId())) {
                throw new BusinessException("Produto repetido no pedido: " + produto.getSku());
            }
            pedido.adicionarItem(produto, itemRequest.quantidadeSolicitada());
        }

        return PedidoSaidaResponse.from(pedidoRepository.save(pedido), null);
    }

    @Transactional
    public PedidoSaidaResponse iniciarSeparacao(Long id) {
        PedidoSaida pedido = findByIdForUpdate(id);
        pedido.iniciarSeparacao();
        return PedidoSaidaResponse.from(pedido, null);
    }

    @Transactional
    public PedidoSaidaResponse separar(Long id) {
        PedidoSaida pedido = findByIdForUpdate(id);
        if (pedido.getStatus() == PedidoSaidaStatus.SEPARADO || pedido.getStatus() == PedidoSaidaStatus.EXPEDIDO) {
            throw new BusinessException("Pedido " + pedido.getStatus().name().toLowerCase() + " não pode ser separado");
        }

        // Ordena por produto para adquirir os locks de estoque sempre na mesma ordem.
        List<PedidoSaidaItem> itens = new ArrayList<>(pedido.getItens());
        itens.sort(Comparator.comparing(item -> item.getProduto().getId()));

        for (PedidoSaidaItem item : itens) {
            BigDecimal restante = item.getQuantidadeSolicitada();
            List<Estoque> saldos = estoqueRepository.buscarDisponiveisParaAtualizar(item.getProduto().getId());

            for (Estoque saldo : saldos) {
                if (restante.signum() == 0) {
                    break;
                }
                BigDecimal usar = saldo.getQuantidade().min(restante);
                saldo.remover(usar);
                if (saldo.getQuantidade().signum() == 0) {
                    estoqueRepository.delete(saldo);
                }
                movimentacaoRepository.save(Movimentacao.saida(
                        item.getProduto(),
                        saldo.getLocalizacao(),
                        saldo.getLote(),
                        usar,
                        "PEDIDO#" + pedido.getId()));
                restante = restante.subtract(usar);
            }

            if (restante.signum() > 0) {
                throw new BusinessException(
                        "Saldo insuficiente para " + item.getProduto().getSku()
                                + ": faltam " + restante.stripTrailingZeros().toPlainString());
            }
            item.separar(item.getQuantidadeSolicitada());
        }

        pedido.separar();
        return PedidoSaidaResponse.from(pedido, null);
    }

    @Transactional
    public PedidoSaidaResponse expedir(Long id, ExpedicaoRequest request) {
        PedidoSaida pedido = findByIdForUpdate(id);
        pedido.expedir();
        Expedicao expedicao = expedicaoRepository.save(
                new Expedicao(pedido, request.transportadora(), request.placa()));
        return PedidoSaidaResponse.from(pedido, expedicao);
    }

    private PedidoSaida findById(Long id) {
        return pedidoRepository.findById(id).orElseThrow(() -> NotFoundException.of("Pedido de saída", id));
    }

    private PedidoSaida findByIdForUpdate(Long id) {
        return pedidoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> NotFoundException.of("Pedido de saída", id));
    }
}
