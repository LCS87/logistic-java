package com.logistic.produto;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.shared.BusinessException;
import com.logistic.shared.NotFoundException;
import com.logistic.shared.PageResponse;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProdutoResponse> listar(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable), ProdutoResponse::from);
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscar(Long id) {
        return ProdutoResponse.from(findById(id));
    }

    @Transactional
    public ProdutoResponse criar(ProdutoRequest request) {
        String sku = request.sku().trim();
        if (repository.existsBySkuIgnoreCase(sku)) {
            throw new BusinessException("Já existe um produto com o SKU " + sku);
        }
        Produto produto = new Produto(sku, request.nome().trim(), request.unidade().trim());
        if (Boolean.FALSE.equals(request.ativo())) {
            produto.inativar();
        }
        return ProdutoResponse.from(repository.save(produto));
    }

    @Transactional
    public ProdutoResponse atualizar(Long id, ProdutoRequest request) {
        Produto produto = findById(id);
        String sku = request.sku().trim();
        if (repository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new BusinessException("Já existe outro produto com o SKU " + sku);
        }
        boolean ativo = request.ativo() == null ? produto.isAtivo() : request.ativo();
        produto.atualizar(sku, request.nome().trim(), request.unidade().trim(), ativo);
        return ProdutoResponse.from(produto);
    }

    @Transactional
    public void inativar(Long id) {
        findById(id).inativar();
    }

    private Produto findById(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Produto", id));
    }
}
