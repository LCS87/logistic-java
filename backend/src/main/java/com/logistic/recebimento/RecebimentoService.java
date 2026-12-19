package com.logistic.recebimento;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.armazem.Armazem;
import com.logistic.armazem.ArmazemRepository;
import com.logistic.estoque.Estoque;
import com.logistic.estoque.EstoqueRepository;
import com.logistic.localizacao.Localizacao;
import com.logistic.localizacao.LocalizacaoRepository;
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
public class RecebimentoService {

    private final RecebimentoRepository recebimentoRepository;
    private final ParceiroRepository parceiroRepository;
    private final ArmazemRepository armazemRepository;
    private final LocalizacaoRepository localizacaoRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueRepository estoqueRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public RecebimentoService(
            RecebimentoRepository recebimentoRepository,
            ParceiroRepository parceiroRepository,
            ArmazemRepository armazemRepository,
            LocalizacaoRepository localizacaoRepository,
            ProdutoRepository produtoRepository,
            EstoqueRepository estoqueRepository,
            MovimentacaoRepository movimentacaoRepository) {
        this.recebimentoRepository = recebimentoRepository;
        this.parceiroRepository = parceiroRepository;
        this.armazemRepository = armazemRepository;
        this.localizacaoRepository = localizacaoRepository;
        this.produtoRepository = produtoRepository;
        this.estoqueRepository = estoqueRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<RecebimentoResumoResponse> listar(RecebimentoStatus status, Pageable pageable) {
        var page = status == null
                ? recebimentoRepository.findAll(pageable)
                : recebimentoRepository.findByStatus(status, pageable);
        return PageResponse.from(page, RecebimentoResumoResponse::from);
    }

    @Transactional(readOnly = true)
    public RecebimentoResponse buscar(Long id) {
        return RecebimentoResponse.from(findById(id));
    }

    @Transactional
    public RecebimentoResponse criar(RecebimentoRequest request) {
        Parceiro fornecedor = parceiroRepository.findById(request.fornecedorId())
                .orElseThrow(() -> NotFoundException.of("Fornecedor", request.fornecedorId()));
        if (fornecedor.getTipo() != TipoParceiro.FORNECEDOR) {
            throw new BusinessException("O parceiro selecionado não é um fornecedor");
        }
        if (!fornecedor.isAtivo()) {
            throw new BusinessException("O fornecedor está inativo");
        }

        Armazem armazem = armazemRepository.findById(request.armazemId())
                .orElseThrow(() -> NotFoundException.of("Armazém", request.armazemId()));

        Localizacao doca = localizacaoRepository.findById(request.docaId())
                .orElseThrow(() -> NotFoundException.of("Localização de doca", request.docaId()));
        if (!doca.getArmazem().getId().equals(armazem.getId())) {
            throw new BusinessException("A doca deve pertencer ao armazém selecionado");
        }
        if (!doca.isAtivo()) {
            throw new BusinessException("A doca selecionada está inativa");
        }

        Recebimento recebimento = new Recebimento(fornecedor, armazem, doca);
        Set<String> chaves = new HashSet<>();
        for (RecebimentoRequest.ItemRequest itemRequest : request.itens()) {
            Produto produto = produtoRepository.findById(itemRequest.produtoId())
                    .orElseThrow(() -> NotFoundException.of("Produto", itemRequest.produtoId()));
            if (!produto.isAtivo()) {
                throw new BusinessException("Produto inativo: " + produto.getSku());
            }
            String lote = normalizarLote(itemRequest.lote());
            if (!chaves.add(produto.getId() + "|" + lote)) {
                throw new BusinessException(
                        "Produto/lote repetido no recebimento: " + produto.getSku() + " / " + (lote.isEmpty() ? "sem lote" : lote));
            }
            recebimento.adicionarItem(produto, lote, itemRequest.quantidadeEsperada());
        }

        return RecebimentoResponse.from(recebimentoRepository.save(recebimento));
    }

    @Transactional
    public RecebimentoResponse conferirItem(Long recebimentoId, Long itemId, ConferirItemRequest request) {
        Recebimento recebimento = findByIdForUpdate(recebimentoId);
        recebimento.conferirItem(itemId, request.quantidadeConferida());
        return RecebimentoResponse.from(recebimento);
    }

    @Transactional
    public RecebimentoResponse concluir(Long id) {
        Recebimento recebimento = findByIdForUpdate(id);

        // Serializa conclusões na mesma doca, evitando corrida na criação de saldos.
        localizacaoRepository.findByIdForUpdate(recebimento.getDoca().getId())
                .orElseThrow(() -> NotFoundException.of("Localização de doca", recebimento.getDoca().getId()));

        recebimento.concluir();

        for (RecebimentoItem item : recebimento.getItens()) {
            BigDecimal quantidade = item.getQuantidadeConferida();
            if (quantidade.signum() == 0) {
                continue;
            }

            Estoque estoque = estoqueRepository
                    .buscarParaAtualizar(item.getProduto().getId(), recebimento.getDoca().getId(), item.getLote())
                    .orElseGet(() -> new Estoque(item.getProduto(), recebimento.getDoca(), item.getLote()));
            estoque.adicionar(quantidade);
            estoqueRepository.save(estoque);

            movimentacaoRepository.save(Movimentacao.entrada(
                    item.getProduto(),
                    recebimento.getDoca(),
                    item.getLote(),
                    quantidade,
                    "RECEBIMENTO#" + recebimento.getId()));
        }

        return RecebimentoResponse.from(recebimento);
    }

    @Transactional
    public RecebimentoResponse cancelar(Long id) {
        Recebimento recebimento = findByIdForUpdate(id);
        recebimento.cancelar();
        return RecebimentoResponse.from(recebimento);
    }

    private Recebimento findById(Long id) {
        return recebimentoRepository.findById(id).orElseThrow(() -> NotFoundException.of("Recebimento", id));
    }

    private Recebimento findByIdForUpdate(Long id) {
        return recebimentoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> NotFoundException.of("Recebimento", id));
    }

    private String normalizarLote(String lote) {
        return lote == null ? "" : lote.trim();
    }
}
