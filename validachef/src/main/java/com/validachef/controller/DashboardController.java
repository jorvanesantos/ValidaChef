package com.validachef.controller;

import com.validachef.dto.DashboardResumoDTO;
import com.validachef.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String exibirDashboard(Model model) {
        DashboardResumoDTO resumo = dashboardService.montarResumoOperacional();

        model.addAttribute("totalInsumos", resumo.getTotalInsumos());
        model.addAttribute("insumosAbaixoMinimoCount", resumo.getInsumosAbaixoMinimoCount());
        model.addAttribute("lotesVencidosCount", resumo.getLotesVencidosCount());
        model.addAttribute("lotesProximosCount", resumo.getLotesProximosCount());
        model.addAttribute("lotesNoPrazoCount", resumo.getLotesNoPrazoCount());
        model.addAttribute("totalLotesCount", resumo.getTotalLotesCount());
        model.addAttribute("percentualVencidos", resumo.getPercentualVencidos());
        model.addAttribute("percentualVencidosEProximos", resumo.getPercentualVencidosEProximos());
        model.addAttribute("lotesDisponiveis", resumo.getLotesDisponiveis());
        model.addAttribute("lotesEmAlerta", resumo.getLotesEmAlerta());
        model.addAttribute("insumosAbaixoMinimo", resumo.getInsumosAbaixoMinimo());
        model.addAttribute("movimentacoesRecentes", resumo.getMovimentacoesRecentes());

        return "dashboard";
    }
}
