package com.validachef;

import com.validachef.controller.AuthController;
import com.validachef.service.CadastroRestauranteService;
import com.validachef.service.UsuarioAutenticadoService;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class AuthControllerTest {

    @Test
    void simulacaoDeRecuperacaoNaoAlteraSenha() {
        CadastroRestauranteService cadastro = mock(CadastroRestauranteService.class);
        UsuarioAutenticadoService usuario = mock(UsuarioAutenticadoService.class);
        AuthController controller = new AuthController(cadastro, usuario);
        RedirectAttributesModelMap atributos = new RedirectAttributesModelMap();

        assertEquals("redirect:/login", controller.redefinirSenhaEsquecida("teste@example.com", atributos));
        assertEquals("Esta é uma demonstração. Nenhuma senha foi alterada.",
                atributos.getFlashAttributes().get("sucesso"));
        verifyNoInteractions(cadastro, usuario);
    }
}
