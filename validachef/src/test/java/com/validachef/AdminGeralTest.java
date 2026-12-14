package com.validachef;

import com.validachef.entity.Usuario;
import com.validachef.enums.PerfilUsuario;
import com.validachef.entity.Restaurante;
import com.validachef.repository.RestauranteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class AdminGeralTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RestauranteRepository restauranteRepository;

    @Test
    void administradorGeralNaoDependeDeRestauranteAtivo() {
        Usuario usuario = new Usuario();
        usuario.setPerfil(PerfilUsuario.ADMIN_GERAL);
        assertTrue(usuario.isEnabled());
        usuario.setAtivo(false);
        assertFalse(usuario.isEnabled());
        usuario.setAtivo(true);
        usuario.setPerfil(PerfilUsuario.ADMIN);
        assertFalse(usuario.isEnabled());
    }

    @Test
    void administradorDeRestauranteNaoAcessaAdministracaoGeral() throws Exception {
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                "responsavel@example.com", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        mockMvc.perform(get("/admin/restaurantes").session(session)).andExpect(status().isForbidden());
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "VALIDACHEF_TEST_ADMIN_EMAIL", matches = ".+")
    void administradorConsegueEntrarESelecionarRestaurante() throws Exception {
        String senha = System.getenv("VALIDACHEF_TEST_ADMIN_PASSWORD");
        assertTrue(senha != null && !senha.isBlank(), "Defina VALIDACHEF_TEST_ADMIN_PASSWORD.");

        var pagina = mockMvc.perform(get("/login")).andExpect(status().isOk()).andReturn();
        Matcher token = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(pagina.getResponse().getContentAsString());
        assertTrue(token.find(), "Formulário de login sem token CSRF.");
        MockHttpSession session = (MockHttpSession) pagina.getRequest().getSession(false);
        var login = mockMvc.perform(post("/login").session(session)
                        .param("_csrf", token.group(1))
                        .param("email", System.getenv("VALIDACHEF_TEST_ADMIN_EMAIL"))
                        .param("senha", senha))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard")).andReturn();
        session = (MockHttpSession) login.getRequest().getSession(false);
        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/restaurantes"));
        var administracao = mockMvc.perform(get("/admin/restaurantes").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/restaurantes")).andReturn();
        Matcher csrf = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(administracao.getResponse().getContentAsString());
        assertTrue(csrf.find(), "Formulário de seleção sem token CSRF.");
        Restaurante restaurante = restauranteRepository.findAll().stream()
                .filter(Restaurante::isAtivo).findFirst().orElseThrow();
        mockMvc.perform(post("/admin/restaurantes/{id}/selecionar", restaurante.getId())
                        .session(session).param("_csrf", csrf.group(1)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
        mockMvc.perform(get("/dashboard").session(session)).andExpect(status().isOk());
    }
}
