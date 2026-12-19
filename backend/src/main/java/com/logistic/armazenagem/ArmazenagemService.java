package com.logistic.armazenagem;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.estoque.Estoque;
import com.logistic.estoque.EstoqueRepository;
import com.logistic.localizacao.Localizacao;
import com.logistic.localizacao.LocalizacaoRepository;
import com.logistic.movimentacao.Movimentacao;
import com.logistic.movimentacao.MovimentacaoRepository;
import com.logistic.produto.Produto;
import com.logistic.produto.ProdutoRepository;
import com.logistic.shared.BusinessException;
import com.logistic.shared.NotFoundException;

@Service
public class ArmazenagemService {

    private final EstoqueRepository estoqueRepository;
    private final LocalizacaoRepository localizacaoRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public ArmazenagemService(
            EstoqueRepository estoqueRepository,
            LocalizacaoRepository localizacaoRepository,
            ProdutoRepository produtoRepository,
            MovimentacaoRepository movimentacaoRepository) {
        this.estoqueRepository = estoqueRepository;
        this.localizacaoRepository = localizacaoRepository;
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public ArmazenagemResponse mover(ArmazenagemRequest request) {
        if (request.origemId().equals(request.destinoId())) {
            throw new BusinessException("Origem e destino devem ser diferentes");
        }

        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> NotFoundException.of("Produto", request.produtoId()));
        String lote = request.lote() == null ? "" : request.lote().trim();

        // Lock determinístico das localizações (evita deadlock com a conclusão de recebimento).
        Long primeiro = Math.min(request.origemId(), request.destinoId());
        Long segundo = Math.max(request.origemId(), request.destinoId());
        localizacaoRepository.findByIdForUpdate(primeiro)
                .orElseThrow(() -> NotFoundException.of("Localização", primeiro));
        localizacaoRepository.findByIdForUpdate(segundo)
                .orElseThrow(() -> NotFoundException.of("Localização", segundo));

        Localizacao origem = localizacaoRepository.findById(request.origemId()).orElseThrow();
        Localizacao destino = localizacaoRepository.findById(request.destinoId()).orElseThrow();
        if (!origem.isAtivo() || !destino.isAtivo()) {
            throw new BusinessException("Origem e destino precisam estar ativos");
        }

        Estoque saldoOrigem = estoqueRepository
                .buscarParaAtualizar(produto.getId(), origem.getId(), lote)
                .orElseThrow(() -> new BusinessException(
                        "Não há saldo do produto " + produto.getSku() + " na origem informada"));

        if (saldoOrigem.getQuantidade().compareTo(request.quantidade()) < 0) {
            throw new BusinessException(
                    "Saldo insuficiente na origem: disponível " + saldoOrigem.getQuantidade()
                            + ", solicitado " + request.quantidade());
        }

        saldoOrigem.remover(request.quantidade());

        Estoque saldoDestino = estoqueRepository
                .buscarParaAtualizar(produto.getId(), destino.getId(), lote)
                .orElseGet(() -> new Estoque(produto, destino, lote));
        saldoDestino.adicionar(request.quantidade());
        estoqueRepository.save(saldoDestino);

        Movimentacao movimentacao = movimentacaoRepository.save(
                Movimentacao.armazenagem(produto, origem, destino, lote, request.quantidade()));

        boolean origemZerada = saldoOrigem.getQuantidade().signum() == 0;
        if (origemZerada) {
            estoqueRepository.delete(saldoOrigem);
        }

        return new ArmazenagemResponse(
                movimentacao.getId(),
                produto.getSku(),
                lote,
                request.quantidade(),
                origem.getCodigo(),
                origemZerada ? java.math.BigDecimal.ZERO : saldoOrigem.getQuantidade(),
                destino.getCodigo(),
                saldoDestino.getQuantidade());
    }
}
