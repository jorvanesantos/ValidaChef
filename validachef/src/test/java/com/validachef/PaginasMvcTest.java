package com.validachef;

import com.validachef.service.UsuarioAutenticadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureMockMvc(addFilters = false)
class PaginasMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @BeforeEach
    void configurarUsuarioDoRestaurante() {
        when(usuarioAutenticadoService.getUsuarioAtualOpcional()).thenReturn(Optional.empty());
        when(usuarioAutenticadoService.getRestauranteIdAtual()).thenReturn(1L);
    }

    @Test
    void deveRenderizarPaginasPrincipais() throws Exception {
        assertView("/", "inicio");
        assertView("/login", "auth/login");
        assertView("/cadastro", "auth/cadastro");
        assertView("/dashboard", "dashboard");
        assertView("/insumos", "insumos/lista");
        assertView("/insumos/novo", "insumos/form");
        assertView("/lotes", "lotes/lista");
        assertView("/lotes/novo", "lotes/form");
        assertView("/movimentacoes", "movimentacoes/lista");
    }

    private void assertView(String path, String viewName) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(view().name(viewName));
    }
}
