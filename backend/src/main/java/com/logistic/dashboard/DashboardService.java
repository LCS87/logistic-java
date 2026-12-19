package com.logistic.dashboard;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.estoque.EstoqueRepository;
import com.logistic.movimentacao.MovimentacaoRepository;
import com.logistic.movimentacao.TipoMovimentacao;
import com.logistic.pedido.PedidoSaidaRepository;
import com.logistic.pedido.PedidoSaidaStatus;
import com.logistic.recebimento.RecebimentoRepository;
import com.logistic.recebimento.RecebimentoStatus;

@Service
public class DashboardService {

    private final EstoqueRepository estoqueRepository;
    private final MovimentacaoRepository movimentacaoRepository;
    private final PedidoSaidaRepository pedidoRepository;
    private final RecebimentoRepository recebimentoRepository;

    public DashboardService(
            EstoqueRepository estoqueRepository,
            MovimentacaoRepository movimentacaoRepository,
            PedidoSaidaRepository pedidoRepository,
            RecebimentoRepository recebimentoRepository) {
        this.estoqueRepository = estoqueRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.pedidoRepository = pedidoRepository;
        this.recebimentoRepository = recebimentoRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse resumo() {
        ZoneId zona = ZoneId.systemDefault();
        Instant inicioDia = LocalDate.now(zona).atStartOfDay(zona).toInstant();
        Instant fimDia = inicioDia.plusSeconds(86_400);

        BigDecimal entradas = movimentacaoRepository.somarPorTipoNoPeriodo(
                TipoMovimentacao.ENTRADA, inicioDia, fimDia);
        BigDecimal saidas = movimentacaoRepository.somarPorTipoNoPeriodo(
                TipoMovimentacao.SAIDA, inicioDia, fimDia);

        long pedidosPendentes = pedidoRepository.countByStatusIn(List.of(
                PedidoSaidaStatus.CRIADO,
                PedidoSaidaStatus.EM_SEPARACAO,
                PedidoSaidaStatus.SEPARADO));

        long recebimentosAbertos = recebimentoRepository.countByStatusIn(List.of(
                RecebimentoStatus.ABERTO,
                RecebimentoStatus.EM_CONFERENCIA));

        return new DashboardResponse(
                estoqueRepository.somarQuantidades(),
                estoqueRepository.contarSaldosAtivos(),
                entradas,
                saidas,
                pedidosPendentes,
                recebimentosAbertos);
    }
}
