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
        model.addAttribute("lotesEmAlerta", resumo.getLotesEmAlerta());
        model.addAttribute("insumosAbaixoMinimo", resumo.getInsumosAbaixoMinimo());
        model.addAttribute("movimentacoesRecentes", resumo.getMovimentacoesRecentes());

        return "dashboard";
    }
}
