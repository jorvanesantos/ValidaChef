package com.validachef.controller;

import com.validachef.repository.RestauranteRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/restaurantes")
public class AdminController {
    private final RestauranteRepository restauranteRepository;

    public AdminController(RestauranteRepository restauranteRepository) {
        this.restauranteRepository = restauranteRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("restaurantes", restauranteRepository.findAll());
        return "admin/restaurantes";
    }

    @PostMapping("/{id}/selecionar")
    public String selecionar(@PathVariable Long id, HttpSession session, RedirectAttributes attributes) {
        var restaurante = restauranteRepository.findById(id);
        if (restaurante.isEmpty() || !restaurante.get().isAtivo()) {
            attributes.addFlashAttribute("erro", "Restaurante não encontrado ou inativo.");
            return "redirect:/admin/restaurantes";
        }
        session.setAttribute("restauranteSelecionadoId", id);
        return "redirect:/dashboard";
    }
}
