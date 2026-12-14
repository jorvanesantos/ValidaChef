package com.validachef.service;

import com.validachef.dto.DashboardResumoDTO;
import com.validachef.dto.LoteValidadeResumoDTO;
import com.validachef.dto.ResumoEstoqueInsumoDTO;
import com.validachef.entity.Movimentacao;
import com.validachef.enums.StatusValidade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final InsumoService insumoService;
    private final LoteService loteService;
    private final MovimentacaoService movimentacaoService;

    public DashboardService(InsumoService insumoService,
                            LoteService loteService,
                            MovimentacaoService movimentacaoService) {
        this.insumoService = insumoService;
        this.loteService = loteService;
        this.movimentacaoService = movimentacaoService;
    }

    @Transactional(readOnly = true)
    public DashboardResumoDTO montarResumoOperacional() {
        List<ResumoEstoqueInsumoDTO> resumoInsumos = insumoService.listarResumoEstoque();
        List<ResumoEstoqueInsumoDTO> insumosAbaixoMinimo = resumoInsumos.stream()
                .filter(ResumoEstoqueInsumoDTO::isAbaixoDoMinimo)
                .toList();

        List<LoteValidadeResumoDTO> lotesDisponiveis = loteService.listarLotesDisponiveis();
        List<LoteValidadeResumoDTO> lotesEmAlerta = lotesDisponiveis.stream()
                .filter(item -> item.getStatusValidade() != StatusValidade.DENTRO_DO_PRAZO)
                .toList();
        long lotesVencidosCount = lotesDisponiveis.stream()
                .filter(item -> item.getStatusValidade() == StatusValidade.VENCIDO)
                .count();
        long lotesProximosCount = lotesDisponiveis.stream()
                .filter(item -> item.getStatusValidade() == StatusValidade.VENCE_HOJE
                        || item.getStatusValidade() == StatusValidade.PROXIMO_DO_VENCIMENTO)
                .count();
        long lotesNoPrazoCount = lotesDisponiveis.stream()
                .filter(item -> item.getStatusValidade() == StatusValidade.DENTRO_DO_PRAZO)
                .count();

        List<Movimentacao> movimentacoesRecentes = movimentacaoService.listarRecentes(6);

        return new DashboardResumoDTO(
                resumoInsumos.size(),
                insumosAbaixoMinimo.size(),
                lotesVencidosCount,
                lotesProximosCount,
                lotesNoPrazoCount,
                lotesDisponiveis,
                lotesEmAlerta,
                insumosAbaixoMinimo,
                movimentacoesRecentes
        );
    }
}
