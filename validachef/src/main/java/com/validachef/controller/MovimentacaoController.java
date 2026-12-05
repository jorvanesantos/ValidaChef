package com.validachef.controller;

import com.validachef.dto.ConsumoValidadeDTO;
import com.validachef.dto.MovimentacaoFormDTO;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.service.InsumoService;
import com.validachef.service.LoteService;
import com.validachef.service.MovimentacaoService;
import com.validachef.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/movimentacoes")
public class MovimentacaoController {

    private final MovimentacaoService movimentacaoService;
    private final InsumoService insumoService;
    private final LoteService loteService;

    public MovimentacaoController(MovimentacaoService movimentacaoService,
                                  InsumoService insumoService,
                                  LoteService loteService) {
        this.movimentacaoService = movimentacaoService;
        this.insumoService = insumoService;
        this.loteService = loteService;
    }

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("consumoValidadeForm")) {
            model.addAttribute("consumoValidadeForm", new ConsumoValidadeDTO());
        }
        if (!model.containsAttribute("movimentacaoForm")) {
            model.addAttribute("movimentacaoForm", new MovimentacaoFormDTO());
        }
        carregarDadosPagina(model);
        return "movimentacoes/lista";
    }

    @PostMapping("/saida-validade")
    public String registrarSaidaPorValidade(@Valid @ModelAttribute("consumoValidadeForm") ConsumoValidadeDTO dto,
                                            BindingResult bindingResult,
                                            Model model,
                                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("movimentacaoForm", new MovimentacaoFormDTO());
            model.addAttribute("abaAtiva", "validade");
            carregarDadosPagina(model);
            return "movimentacoes/lista";
        }

        try {
            movimentacaoService.registrarSaidaPorValidade(dto);
            redirectAttributes.addFlashAttribute("sucesso", "Saída por validade registrada com sucesso.");
            return "redirect:/movimentacoes";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("movimentacaoForm", new MovimentacaoFormDTO());
            model.addAttribute("abaAtiva", "validade");
            carregarDadosPagina(model);
            return "movimentacoes/lista";
        }
    }

    @PostMapping("/manual")
    public String registrarManual(@Valid @ModelAttribute("movimentacaoForm") MovimentacaoFormDTO dto,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("consumoValidadeForm", new ConsumoValidadeDTO());
            model.addAttribute("abaAtiva", "manual");
            carregarDadosPagina(model);
            return "movimentacoes/lista";
        }

        try {
            movimentacaoService.registrarMovimentacao(dto);
            redirectAttributes.addFlashAttribute("sucesso", "Movimentação registrada com sucesso.");
            return "redirect:/movimentacoes";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("consumoValidadeForm", new ConsumoValidadeDTO());
            model.addAttribute("abaAtiva", "manual");
            carregarDadosPagina(model);
            return "movimentacoes/lista";
        }
    }

    private void carregarDadosPagina(Model model) {
        model.addAttribute("movimentacoes", movimentacaoService.listarHistorico());
        model.addAttribute("insumos", insumoService.listarAtivos());
        model.addAttribute("lotes", loteService.listarLotesDisponiveis());
        model.addAttribute("tiposMovimentacao", TipoMovimentacao.values());
    }
}
