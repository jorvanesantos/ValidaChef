package com.validachef.controller;

import com.validachef.dto.LoteValidadeResumoDTO;
import com.validachef.dto.ResumoEstoqueInsumoDTO;
import com.validachef.enums.StatusValidade;
import com.validachef.service.InsumoService;
import com.validachef.service.LoteService;
import com.validachef.service.MovimentacaoEstoqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final InsumoService insumoService;
    private final LoteService loteService;
    private final MovimentacaoEstoqueService movimentacaoService;

    public DashboardController(InsumoService insumoService,
                               LoteService loteService,
                               MovimentacaoEstoqueService movimentacaoService) {
        this.insumoService = insumoService;
        this.loteService = loteService;
        this.movimentacaoService = movimentacaoService;
    }

    @GetMapping("/dashboard")
    public String exibirDashboard(Model model) {
        List<ResumoEstoqueInsumoDTO> resumoInsumos = insumoService.listarResumoEstoque();
        List<ResumoEstoqueInsumoDTO> insumosAbaixoMinimo = resumoInsumos.stream()
                .filter(ResumoEstoqueInsumoDTO::isAbaixoDoMinimo)
                .toList();

        List<LoteValidadeResumoDTO> lotesEmAlerta = loteService.listarLotesEmAlertaOuVencidos();
        long lotesVencidosCount = lotesEmAlerta.stream()
                .filter(item -> item.getStatusValidade() == StatusValidade.VENCIDO)
                .count();
        long lotesProximosCount = lotesEmAlerta.stream()
                .filter(item -> item.getStatusValidade() == StatusValidade.VENCE_HOJE
                        || item.getStatusValidade() == StatusValidade.PROXIMO_DO_VENCIMENTO)
                .count();

        var movimentacoesRecentes = movimentacaoService.listarHistorico().stream()
                .limit(6)
                .toList();

        model.addAttribute("totalInsumos", resumoInsumos.size());
        model.addAttribute("insumosAbaixoMinimoCount", insumosAbaixoMinimo.size());
        model.addAttribute("lotesVencidosCount", lotesVencidosCount);
        model.addAttribute("lotesProximosCount", lotesProximosCount);
        model.addAttribute("lotesEmAlerta", lotesEmAlerta);
        model.addAttribute("insumosAbaixoMinimo", insumosAbaixoMinimo);
        model.addAttribute("movimentacoesRecentes", movimentacoesRecentes);

        return "dashboard";
    }
}
