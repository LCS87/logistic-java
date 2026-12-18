package com.logistic.parceiro;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.shared.NotFoundException;
import com.logistic.shared.PageResponse;

@Service
public class ParceiroService {

    private final ParceiroRepository repository;

    public ParceiroService(ParceiroRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ParceiroResponse> listar(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable), ParceiroResponse::from);
    }

    @Transactional(readOnly = true)
    public ParceiroResponse buscar(Long id) {
        return ParceiroResponse.from(findById(id));
    }

    @Transactional
    public ParceiroResponse criar(ParceiroRequest request) {
        Parceiro parceiro = new Parceiro(
                request.tipo(),
                request.nome().trim(),
                normalizarDocumento(request.documento()));
        if (Boolean.FALSE.equals(request.ativo())) {
            parceiro.inativar();
        }
        return ParceiroResponse.from(repository.save(parceiro));
    }

    @Transactional
    public ParceiroResponse atualizar(Long id, ParceiroRequest request) {
        Parceiro parceiro = findById(id);
        boolean ativo = request.ativo() == null ? parceiro.isAtivo() : request.ativo();
        parceiro.atualizar(
                request.tipo(),
                request.nome().trim(),
                normalizarDocumento(request.documento()),
                ativo);
        return ParceiroResponse.from(parceiro);
    }

    @Transactional
    public void inativar(Long id) {
        findById(id).inativar();
    }

    private Parceiro findById(Long id) {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of("Parceiro", id));
    }

    private String normalizarDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            return null;
        }
        return documento.trim();
    }
}
