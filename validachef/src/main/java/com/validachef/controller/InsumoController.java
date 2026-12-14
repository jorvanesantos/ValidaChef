package com.validachef.controller;

import com.validachef.dto.InsumoFormDTO;
import com.validachef.dto.ResumoEstoqueInsumoDTO;
import com.validachef.entity.Insumo;
import com.validachef.enums.CategoriaInsumo;
import com.validachef.enums.UnidadeMedida;
import com.validachef.service.CadastroInsumoService;
import com.validachef.service.InsumoService;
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
@RequestMapping("/insumos")
public class InsumoController {

    private final InsumoService insumoService;
    private final CadastroInsumoService cadastroInsumoService;

    public InsumoController(InsumoService insumoService, CadastroInsumoService cadastroInsumoService) {
        this.insumoService = insumoService;
        this.cadastroInsumoService = cadastroInsumoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String busca,
                         @RequestParam(required = false) CategoriaInsumo categoria,
                         Model model) {
        List<ResumoEstoqueInsumoDTO> insumos = insumoService.listarResumoEstoque(busca, categoria);

        model.addAttribute("insumos", insumos);
        model.addAttribute("categorias", CategoriaInsumo.values());
        model.addAttribute("busca", busca != null ? busca : "");
        model.addAttribute("categoriaSelecionada", categoria);

        return "insumos/lista";
    }

    @GetMapping("/novo")
    public String novoFormulario(Model model) {
        model.addAttribute("insumoForm", new InsumoFormDTO());
        prepararOpcoesFormulario(model, false);
        return "insumos/form";
    }

    @GetMapping("/{id}/editar")
    public String editarFormulario(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Insumo insumo = insumoService.buscarPorId(id);
            InsumoFormDTO dto = new InsumoFormDTO();
            dto.setId(insumo.getId());
            dto.setNome(insumo.getNome());
            dto.setCategoria(insumo.getCategoria());
            dto.setUnidadeMedida(insumo.getUnidadeMedida());
            dto.setEstoqueMinimo(insumo.getEstoqueMinimo());
            dto.setDescricao(insumo.getDescricao());

            model.addAttribute("insumoForm", dto);
            prepararOpcoesFormulario(model, true);
            return "insumos/form";
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            return "redirect:/insumos";
        }
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("insumoForm") InsumoFormDTO dto,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        boolean edicao = dto.getId() != null;
        if (bindingResult.hasErrors()) {
            prepararOpcoesFormulario(model, edicao);
            return "insumos/form";
        }

        try {
            cadastroInsumoService.salvar(dto);
            redirectAttributes.addFlashAttribute("sucesso",
                    edicao ? "Insumo atualizado com sucesso."
                            : (dto.isRegistrarLoteInicial() ? "Insumo e lote inicial cadastrados com sucesso." : "Insumo cadastrado com sucesso."));
            return "redirect:/insumos";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            prepararOpcoesFormulario(model, edicao);
            return "insumos/form";
        }
    }

    @PostMapping("/{id}/inativar")
    public String inativar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            insumoService.inativar(id);
            redirectAttributes.addFlashAttribute("sucesso", "Insumo inativado com sucesso.");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/insumos";
    }

    private void prepararOpcoesFormulario(Model model, boolean edicao) {
        model.addAttribute("categorias", CategoriaInsumo.values());
        model.addAttribute("unidades", UnidadeMedida.values());
        model.addAttribute("edicao", edicao);
    }
}
