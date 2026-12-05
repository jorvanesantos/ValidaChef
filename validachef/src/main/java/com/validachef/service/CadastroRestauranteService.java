package com.validachef.service;

import com.validachef.dto.CadastroRestauranteDTO;
import com.validachef.entity.Restaurante;
import com.validachef.entity.Usuario;
import com.validachef.enums.PerfilUsuario;
import com.validachef.repository.RestauranteRepository;
import com.validachef.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastroRestauranteService {

    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public CadastroRestauranteService(RestauranteRepository restauranteRepository,
                                      UsuarioRepository usuarioRepository,
                                      PasswordEncoder passwordEncoder) {
        this.restauranteRepository = restauranteRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario cadastrar(CadastroRestauranteDTO dto) {
        String emailNormalizado = dto.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new RegraNegocioException("Já existe uma conta cadastrada com este e-mail.");
        }

        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new RegraNegocioException("A confirmação de senha não confere.");
        }

        String cnpjNormalizado = normalizarOpcional(dto.getCnpj());
        if (cnpjNormalizado != null && restauranteRepository.existsByCnpj(cnpjNormalizado)) {
            throw new RegraNegocioException("Já existe um restaurante cadastrado com este CNPJ.");
        }

        Restaurante restaurante = new Restaurante();
        restaurante.setNome(dto.getNomeRestaurante().trim());
        restaurante.setCnpj(cnpjNormalizado);
        restaurante.setTelefone(normalizarOpcional(dto.getTelefone()));
        String emailComercial = normalizarOpcional(dto.getEmailRestaurante());
        restaurante.setEmail(emailComercial != null ? emailComercial.toLowerCase() : null);
        restaurante.setAtivo(true);

        Restaurante restauranteSalvo = restauranteRepository.save(restaurante);

        Usuario usuario = new Usuario();
        usuario.setRestaurante(restauranteSalvo);
        usuario.setNome(dto.getNomeResponsavel().trim());
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(dto.getSenha()));
        usuario.setPerfil(PerfilUsuario.ADMIN);
        usuario.setAtivo(true);

        return usuarioRepository.save(usuario);
    }

    private String normalizarOpcional(String valor) {
        return valor != null && !valor.isBlank() ? valor.trim() : null;
    }
}
