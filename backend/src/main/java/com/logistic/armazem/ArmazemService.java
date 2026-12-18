package com.logistic.armazem;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.shared.BusinessException;
import com.logistic.shared.NotFoundException;
import com.logistic.shared.PageResponse;

@Service
public class ArmazemService {

    private final ArmazemRepository repository;

    public ArmazemService(ArmazemRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ArmazemResponse> listar(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable), ArmazemResponse::from);
    }

    @Transactional(readOnly = true)
    public ArmazemResponse buscar(Long id) {
        return ArmazemResponse.from(findById(id));
    }

    @Transactional
    public ArmazemResponse criar(ArmazemRequest request) {
        String codigo = request.codigo().trim();
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessException("Já existe um armazém com o código " + codigo);
        }
        Armazem armazem = new Armazem(codigo, request.nome().trim());
        if (Boolean.FALSE.equals(request.ativo())) {
            armazem.inativar();
        }
        return ArmazemResponse.from(repository.save(armazem));
    }

    @Transactional
    public ArmazemResponse atualizar(Long id, ArmazemRequest request) {
        Armazem armazem = findById(id);
        String codigo = request.codigo().trim();
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new BusinessException("Já existe outro armazém com o código " + codigo);
        }
        boolean ativo = request.ativo() == null ? armazem.isAtivo() : request.ativo();
        armazem.atualizar(codigo, request.nome().trim(), ativo);
        return ArmazemResponse.from(armazem);
    }

    @Transactional
    public void inativar(Long id) {
        findById(id).inativar();
    }

    private Armazem findById(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Armazém", id));
    }
}
