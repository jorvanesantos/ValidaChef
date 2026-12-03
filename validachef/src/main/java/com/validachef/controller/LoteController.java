package com.validachef.controller;

import com.validachef.dto.LoteFormDTO;
import com.validachef.dto.LoteValidadeResumoDTO;
import com.validachef.enums.StatusValidade;
import com.validachef.service.InsumoService;
import com.validachef.service.LoteService;
import com.validachef.service.MovimentacaoEstoqueService;
import com.validachef.service.RegraNegocioException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/lotes")
public class LoteController {

    private final LoteService loteService;
    private final InsumoService insumoService;
    private final MovimentacaoEstoqueService movimentacaoService;

    public LoteController(LoteService loteService,
                          InsumoService insumoService,
                          MovimentacaoEstoqueService movimentacaoService) {
        this.loteService = loteService;
        this.insumoService = insumoService;
        this.movimentacaoService = movimentacaoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) StatusValidade status, Model model) {
        List<LoteValidadeResumoDTO> lotes = loteService.listarLotesDisponiveisFefo().stream()
                .filter(item -> status == null || item.getStatusValidade() == status)
                .toList();

        model.addAttribute("lotes", lotes);
        model.addAttribute("statusSelecionado", status);
        return "lotes/lista";
    }

    @GetMapping("/novo")
    public String novoFormulario(Model model) {
        model.addAttribute("loteForm", new LoteFormDTO());
        model.addAttribute("insumos", insumoService.listarAtivos());
        return "lotes/form";
    }

    @PostMapping("/novo")
    public String registrarEntrada(@Valid @ModelAttribute("loteForm") LoteFormDTO dto,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("insumos", insumoService.listarAtivos());
            return "lotes/form";
        }

        try {
            loteService.registrarEntrada(dto);
            redirectAttributes.addFlashAttribute("sucesso", "Lote registrado e entrada lançada no estoque.");
            return "redirect:/lotes";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("insumos", insumoService.listarAtivos());
            return "lotes/form";
        }
    }

    @PostMapping("/{id}/descartar")
    public String descartar(@PathVariable Long id,
                            @RequestParam(required = false) String motivo,
                            @RequestParam(required = false, defaultValue = "/lotes") String retorno,
                            RedirectAttributes redirectAttributes) {
        try {
            movimentacaoService.descartarLoteVencido(id, motivo);
            redirectAttributes.addFlashAttribute("sucesso", "Descarte do lote registrado com sucesso.");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        String destino = "/dashboard".equals(retorno) ? "/dashboard" : "/lotes";
        return "redirect:" + destino;
    }
}
