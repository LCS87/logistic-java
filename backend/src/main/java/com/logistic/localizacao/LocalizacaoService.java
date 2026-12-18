package com.logistic.localizacao;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.armazem.Armazem;
import com.logistic.armazem.ArmazemRepository;
import com.logistic.shared.BusinessException;
import com.logistic.shared.NotFoundException;
import com.logistic.shared.PageResponse;

@Service
public class LocalizacaoService {

    private final LocalizacaoRepository repository;
    private final ArmazemRepository armazemRepository;

    public LocalizacaoService(LocalizacaoRepository repository, ArmazemRepository armazemRepository) {
        this.repository = repository;
        this.armazemRepository = armazemRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<LocalizacaoResponse> listar(Long armazemId, Pageable pageable) {
        var page = armazemId == null
                ? repository.findAll(pageable)
                : repository.findByArmazemId(armazemId, pageable);
        return PageResponse.from(page, LocalizacaoResponse::from);
    }

    @Transactional(readOnly = true)
    public LocalizacaoResponse buscar(Long id) {
        return LocalizacaoResponse.from(findById(id));
    }

    @Transactional
    public LocalizacaoResponse criar(LocalizacaoRequest request) {
        String codigo = normalizarCodigo(request.codigo());
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessException("Já existe uma localização com o código " + codigo);
        }
        Armazem armazem = findArmazemAtivo(request.armazemId());
        Localizacao localizacao = new Localizacao(codigo, armazem, request.capacidade());
        if (Boolean.FALSE.equals(request.ativo())) {
            localizacao.inativar();
        }
        return LocalizacaoResponse.from(repository.save(localizacao));
    }

    @Transactional
    public LocalizacaoResponse atualizar(Long id, LocalizacaoRequest request) {
        Localizacao localizacao = findById(id);
        String codigo = normalizarCodigo(request.codigo());
        if (repository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new BusinessException("Já existe outra localização com o código " + codigo);
        }
        Armazem armazem = findArmazemAtivo(request.armazemId());
        boolean ativo = request.ativo() == null ? localizacao.isAtivo() : request.ativo();
        localizacao.atualizar(codigo, armazem, request.capacidade(), ativo);
        return LocalizacaoResponse.from(localizacao);
    }

    @Transactional
    public void inativar(Long id) {
        findById(id).inativar();
    }

    private Localizacao findById(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Localização", id));
    }

    private Armazem findArmazemAtivo(Long armazemId) {
        Armazem armazem = armazemRepository.findById(armazemId)
                .orElseThrow(() -> NotFoundException.of("Armazém", armazemId));
        if (!armazem.isAtivo()) {
            throw new BusinessException("O armazém " + armazem.getCodigo() + " está inativo");
        }
        return armazem;
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase();
    }
}
