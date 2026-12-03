package com.validachef.controller;

import com.validachef.entity.Usuario;
import com.validachef.service.UsuarioAutenticadoService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public GlobalModelAttributes(UsuarioAutenticadoService usuarioAutenticadoService) {
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @ModelAttribute("usuarioAtual")
    public Usuario adicionarUsuarioAtual() {
        return usuarioAutenticadoService.getUsuarioAtualOpcional().orElse(null);
    }
}
