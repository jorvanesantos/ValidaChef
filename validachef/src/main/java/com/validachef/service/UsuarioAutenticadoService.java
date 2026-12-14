package com.validachef.service;

import com.validachef.entity.Restaurante;
import com.validachef.entity.Usuario;
import com.validachef.enums.PerfilUsuario;
import com.validachef.repository.RestauranteRepository;
import com.validachef.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioAutenticadoService {

    private final UsuarioRepository usuarioRepository;
    private final RestauranteRepository restauranteRepository;
    private final HttpServletRequest request;

    public UsuarioAutenticadoService(UsuarioRepository usuarioRepository, RestauranteRepository restauranteRepository,
                                     HttpServletRequest request) {
        this.usuarioRepository = usuarioRepository;
        this.restauranteRepository = restauranteRepository;
        this.request = request;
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
        Usuario usuario = getUsuarioAtual();
        if (usuario.getPerfil() != PerfilUsuario.ADMIN_GERAL) {
            return usuario.getRestaurante();
        }
        HttpSession sessao = request.getSession(false);
        Object id = sessao != null ? sessao.getAttribute("restauranteSelecionadoId") : null;
        if (!(id instanceof Long restauranteId)) {
            throw new RegraNegocioException("Selecione um restaurante para continuar.");
        }
        return restauranteRepository.findById(restauranteId)
                .filter(Restaurante::isAtivo)
                .orElseThrow(() -> new RegraNegocioException("Restaurante selecionado não está disponível."));
    }

    public Long getRestauranteIdAtual() {
        return getRestauranteAtual().getId();
    }
}
