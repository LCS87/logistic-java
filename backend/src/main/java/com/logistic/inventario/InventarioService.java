package com.logistic.inventario;

import java.math.BigDecimal;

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
public class InventarioService {

    private final EstoqueRepository estoqueRepository;
    private final LocalizacaoRepository localizacaoRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public InventarioService(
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
    public InventarioResponse ajustar(InventarioRequest request) {
        Produto produto = produtoRepository.findById(request.produtoId())
                .orElseThrow(() -> NotFoundException.of("Produto", request.produtoId()));

        // Serializa ajustes e conclusões que tocam a mesma localização.
        Localizacao localizacao = localizacaoRepository.findByIdForUpdate(request.localizacaoId())
                .orElseThrow(() -> NotFoundException.of("Localização", request.localizacaoId()));
        if (!localizacao.isAtivo()) {
            throw new BusinessException("A localização está inativa");
        }

        String lote = request.lote() == null ? "" : request.lote().trim();
        Estoque estoque = estoqueRepository
                .buscarParaAtualizar(produto.getId(), localizacao.getId(), lote)
                .orElse(null);

        BigDecimal saldoAnterior = estoque == null ? BigDecimal.ZERO : estoque.getQuantidade();
        BigDecimal saldoNovo = request.quantidadeContada();
        BigDecimal diferenca = saldoNovo.subtract(saldoAnterior);

        if (diferenca.signum() == 0) {
            return new InventarioResponse(
                    produto.getSku(),
                    localizacao.getCodigo(),
                    lote,
                    saldoAnterior,
                    saldoNovo,
                    BigDecimal.ZERO,
                    null);
        }

        if (estoque == null) {
            Estoque novo = new Estoque(produto, localizacao, lote);
            novo.adicionar(saldoNovo);
            estoqueRepository.save(novo);
        } else {
            estoque.adicionar(diferenca);
            if (estoque.getQuantidade().signum() == 0) {
                estoqueRepository.delete(estoque);
            } else {
                estoqueRepository.save(estoque);
            }
        }

        Movimentacao movimentacao = movimentacaoRepository.save(Movimentacao.ajuste(
                produto,
                diferenca.signum() < 0 ? localizacao : null,
                diferenca.signum() > 0 ? localizacao : null,
                lote,
                diferenca.abs(),
                request.justificativa().trim()));

        return new InventarioResponse(
                produto.getSku(),
                localizacao.getCodigo(),
                lote,
                saldoAnterior,
                saldoNovo,
                diferenca,
                movimentacao.getId());
    }
}
