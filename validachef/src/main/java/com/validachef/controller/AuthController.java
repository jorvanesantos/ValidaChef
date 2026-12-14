package com.validachef.controller;

import com.validachef.dto.CadastroRestauranteDTO;
import com.validachef.service.CadastroRestauranteService;
import com.validachef.service.RegraNegocioException;
import com.validachef.service.UsuarioAutenticadoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final CadastroRestauranteService cadastroRestauranteService;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public AuthController(CadastroRestauranteService cadastroRestauranteService,
                          UsuarioAutenticadoService usuarioAutenticadoService) {
        this.cadastroRestauranteService = cadastroRestauranteService;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @GetMapping("/login")
    public String exibirLogin(@RequestParam(required = false) String erro,
                              @RequestParam(required = false) String saiu,
                              Model model) {
        if (usuarioAutenticadoService.getUsuarioAtualOpcional().isPresent()) {
            return "redirect:/dashboard";
        }
        if (erro != null) {
            model.addAttribute("erro", "E-mail ou senha inválidos.");
        }
        if (saiu != null) {
            model.addAttribute("sucesso", "Sessão encerrada com sucesso.");
        }
        return "auth/login";
    }

    @GetMapping("/esqueci-senha")
    public String exibirEsqueciSenha(Model model) {
        if (usuarioAutenticadoService.getUsuarioAtualOpcional().isPresent()) {
            return "redirect:/dashboard";
        }
        return "auth/esqueci-senha";
    }

    @PostMapping("/esqueci-senha")
    public String redefinirSenhaEsquecida(@RequestParam("email") String email,
                                          RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("sucesso",
                "Esta é uma demonstração. Nenhuma senha foi alterada.");
        return "redirect:/login";
    }

    @GetMapping("/cadastro")
    public String exibirCadastro(Model model) {
        if (usuarioAutenticadoService.getUsuarioAtualOpcional().isPresent()) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("cadastroForm")) {
            model.addAttribute("cadastroForm", new CadastroRestauranteDTO());
        }
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrarRestaurante(@Valid @ModelAttribute("cadastroForm") CadastroRestauranteDTO dto,
                                       BindingResult bindingResult,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        if (dto.getSenha() != null && dto.getConfirmarSenha() != null
                && !dto.getConfirmarSenha().isBlank()
                && !dto.getSenha().equals(dto.getConfirmarSenha())) {
            bindingResult.rejectValue("confirmarSenha", "confirmarSenha.invalida",
                    "A confirmação de senha não confere.");
        }

        if (bindingResult.hasErrors()) {
            return "auth/cadastro";
        }

        try {
            cadastroRestauranteService.cadastrar(dto);
            redirectAttributes.addFlashAttribute("sucesso",
                    "Restaurante cadastrado com sucesso. Faça login para acessar o painel.");
            return "redirect:/login";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            return "auth/cadastro";
        }
    }
}
