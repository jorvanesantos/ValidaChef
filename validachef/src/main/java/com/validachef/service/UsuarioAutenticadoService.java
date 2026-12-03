package com.validachef.service;

import com.validachef.entity.Restaurante;
import com.validachef.entity.Usuario;
import com.validachef.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioAutenticadoService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> getUsuarioAtualOpcional() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.empty();
        }
        return usuarioRepository.findByEmailIgnoreCase(authentication.getName());
    }

    public Usuario getUsuarioAtual() {
        return getUsuarioAtualOpcional()
                .orElseThrow(() -> new RegraNegocioException("Sessão inválida ou usuário não autenticado."));
    }

    public Restaurante getRestauranteAtual() {
        return getUsuarioAtual().getRestaurante();
    }

    public Long getRestauranteIdAtual() {
        return getRestauranteAtual().getId();
    }
}
