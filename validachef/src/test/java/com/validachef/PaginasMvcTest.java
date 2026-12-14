package com.validachef;

import com.validachef.service.UsuarioAutenticadoService;
import com.validachef.service.CadastroInsumoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureMockMvc(addFilters = false)
class PaginasMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioAutenticadoService usuarioAutenticadoService;

    @MockitoBean
    private CadastroInsumoService cadastroInsumoService;

    @BeforeEach
    void configurarUsuarioDoRestaurante() {
        when(usuarioAutenticadoService.getUsuarioAtualOpcional()).thenReturn(Optional.empty());
        when(usuarioAutenticadoService.getRestauranteIdAtual()).thenReturn(1L);
    }

    @Test
    void deveRenderizarPaginasPrincipais() throws Exception {
        assertView("/", "inicio");
        assertView("/login", "auth/login");
        assertView("/esqueci-senha", "auth/esqueci-senha");
        assertView("/cadastro", "auth/cadastro");
        assertView("/dashboard", "dashboard");
        assertView("/insumos", "insumos/lista");
        assertView("/insumos/novo", "insumos/form");
        assertView("/lotes", "lotes/lista");
        assertView("/lotes/novo", "lotes/form");
        assertView("/movimentacoes", "movimentacoes/lista");
    }

    @Test
    void deveExibirLegendaDaDistribuicaoDeValidade() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Situação dos lotes")))
                .andExpect(content().string(containsString("Vencem hoje ou em breve")))
                .andExpect(content().string(containsString("Dentro do prazo")))
                .andExpect(content().string(containsString("data-validade-filtro=\"PROXIMOS\"")))
                .andExpect(content().string(containsString("data-validade-filtro=\"DENTRO_DO_PRAZO\"")))
                .andExpect(content().string(matchesPattern("(?s).*style=\"--vencidos: [0-9.]+%; --alerta: [0-9.]+%;\".*")));
    }

    @Test
    void deveCadastrarInsumoComValidadeDoLoteInicial() throws Exception {
        mockMvc.perform(post("/insumos/salvar")
                        .param("nome", "Arroz")
                        .param("categoria", "SECO_GRAO")
                        .param("unidadeMedida", "KG")
                        .param("estoqueMinimo", "1")
                        .param("registrarLoteInicial", "true")
                        .param("loteInicial.numeroLote", "L-01")
                        .param("loteInicial.quantidadeInicial", "5")
                        .param("loteInicial.dataEntrada", "2026-12-01")
                        .param("loteInicial.dataValidade", "2026-12-20"))
                .andExpect(status().is3xxRedirection());

        verify(cadastroInsumoService).salvar(argThat(dto ->
                dto.isRegistrarLoteInicial() && dto.getLoteInicial().getDataValidade().toString().equals("2026-12-20")));
    }

    @Test
    void deveExigirDadosCompletosQuandoLoteInicialForSelecionado() throws Exception {
        mockMvc.perform(post("/insumos/salvar")
                        .param("nome", "Arroz")
                        .param("categoria", "SECO_GRAO")
                        .param("unidadeMedida", "KG")
                        .param("estoqueMinimo", "1")
                        .param("registrarLoteInicial", "true")
                        .param("loteInicial.numeroLote", "L-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("insumos/form"))
                .andExpect(model().attributeHasFieldErrors("insumoForm", "loteInicialCompleto"));

        verify(cadastroInsumoService, never()).salvar(any());
    }

    private void assertView(String path, String viewName) throws Exception {
        mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(view().name(viewName));
    }
}
