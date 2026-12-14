package com.validachef;

import com.validachef.dto.InsumoFormDTO;
import com.validachef.dto.LoteFormDTO;
import com.validachef.dto.ResumoEstoqueInsumoDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Restaurante;
import com.validachef.enums.CategoriaInsumo;
import com.validachef.enums.UnidadeMedida;
import com.validachef.repository.InsumoRepository;
import com.validachef.repository.LoteRepository;
import com.validachef.service.InsumoService;
import com.validachef.service.CadastroInsumoService;
import com.validachef.service.LoteService;
import com.validachef.service.RegraNegocioException;
import com.validachef.service.UsuarioAutenticadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class InsumoServiceTest {

    @Mock
    private InsumoRepository insumoRepository;

    @Mock
    private LoteRepository loteRepository;

    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;

    private InsumoService service;

    @BeforeEach
    void setUp() {
        service = new InsumoService(insumoRepository, loteRepository, usuarioAutenticadoService);
    }

    @Test
    void deveListarResumoDeEstoqueComConsultaAgregadaUnica() {
        Restaurante restaurante = new Restaurante();
        restaurante.setId(1L);

        Insumo frango = new Insumo();
        frango.setId(10L);
        frango.setRestaurante(restaurante);
        frango.setNome("Peito de Frango");
        frango.setCategoria(CategoriaInsumo.PROTEINA);
        frango.setUnidadeMedida(UnidadeMedida.KG);
        frango.setEstoqueMinimo(new BigDecimal("5.000"));
        frango.setAtivo(true);

        Insumo tomate = new Insumo();
        tomate.setId(20L);
        tomate.setRestaurante(restaurante);
        tomate.setNome("Tomate Italiano");
        tomate.setCategoria(CategoriaInsumo.HORTIFRUTI);
        tomate.setUnidadeMedida(UnidadeMedida.KG);
        tomate.setEstoqueMinimo(new BigDecimal("3.000"));
        tomate.setAtivo(true);

        when(usuarioAutenticadoService.getRestauranteIdAtual()).thenReturn(1L);
        when(insumoRepository.findByRestauranteIdAndAtivoTrueOrderByNomeAsc(1L))
                .thenReturn(List.of(frango, tomate));
        when(loteRepository.somarEstoqueDisponivelAgrupadoPorInsumo(1L))
                .thenReturn(List.<Object[]>of(new Object[]{10L, new BigDecimal("2.500")}));

        List<ResumoEstoqueInsumoDTO> resumo = service.listarResumoEstoque();

        assertEquals(2, resumo.size());
        assertEquals(0, new BigDecimal("2.500").compareTo(resumo.get(0).getEstoqueAtual()));
        assertTrue(resumo.get(0).isAbaixoDoMinimo());
        assertEquals(0, BigDecimal.ZERO.compareTo(resumo.get(1).getEstoqueAtual()));
        verify(loteRepository, times(1)).somarEstoqueDisponivelAgrupadoPorInsumo(1L);
    }

    @Test
    void deveReativarInsumoInativoAoCadastrarComMesmoNome() {
        Restaurante restaurante = new Restaurante();
        restaurante.setId(1L);

        Insumo inativo = new Insumo();
        inativo.setId(15L);
        inativo.setRestaurante(restaurante);
        inativo.setNome("Queijo Mussarela");
        inativo.setAtivo(false);

        when(usuarioAutenticadoService.getRestauranteAtual()).thenReturn(restaurante);
        when(insumoRepository.findByNomeIgnoreCaseAndRestauranteId("Queijo Mussarela", 1L))
                .thenReturn(Optional.of(inativo));
        when(insumoRepository.save(any(Insumo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InsumoFormDTO dto = new InsumoFormDTO();
        dto.setNome("Queijo Mussarela");
        dto.setCategoria(CategoriaInsumo.LATICINIO);
        dto.setUnidadeMedida(UnidadeMedida.KG);
        dto.setEstoqueMinimo(new BigDecimal("4.000"));

        Insumo salvo = service.salvar(dto);

        assertEquals(15L, salvo.getId());
        assertTrue(salvo.isAtivo());
        assertEquals(CategoriaInsumo.LATICINIO, salvo.getCategoria());
    }

    @Test
    void deveRegistrarLoteInicialComValidadeDoFormulario() {
        InsumoService insumoService = mock(InsumoService.class);
        LoteService loteService = mock(LoteService.class);
        InsumoFormDTO dto = new InsumoFormDTO();
        dto.setRegistrarLoteInicial(true);
        dto.getLoteInicial().setNumeroLote("L-01");
        dto.getLoteInicial().setQuantidadeInicial(new BigDecimal("5.000"));
        dto.getLoteInicial().setDataEntrada(LocalDate.of(2026, 12, 1));
        dto.getLoteInicial().setDataValidade(LocalDate.of(2026, 12, 20));
        Insumo insumo = new Insumo();
        insumo.setId(42L);
        when(insumoService.salvar(dto)).thenReturn(insumo);

        new CadastroInsumoService(insumoService, loteService).salvar(dto);

        ArgumentCaptor<LoteFormDTO> captor = ArgumentCaptor.forClass(LoteFormDTO.class);
        verify(loteService).registrarEntrada(captor.capture());
        LoteFormDTO lote = captor.getValue();
        assertEquals(42L, lote.getInsumoId());
        assertEquals("L-01", lote.getNumeroLote());
        assertEquals(new BigDecimal("5.000"), lote.getQuantidadeInicial());
        assertEquals(LocalDate.of(2026, 12, 1), lote.getDataEntrada());
        assertEquals(LocalDate.of(2026, 12, 20), lote.getDataValidade());
    }

    @Test
    void devePermitirCadastroSemLote() {
        InsumoService insumoService = mock(InsumoService.class);
        LoteService loteService = mock(LoteService.class);
        InsumoFormDTO dto = new InsumoFormDTO();
        when(insumoService.salvar(dto)).thenReturn(new Insumo());

        new CadastroInsumoService(insumoService, loteService).salvar(dto);

        verify(loteService, never()).registrarEntrada(any());
    }

    @Test
    void devePropagarFalhaDoLoteParaReverterCadastro() {
        InsumoService insumoService = mock(InsumoService.class);
        LoteService loteService = mock(LoteService.class);
        InsumoFormDTO dto = new InsumoFormDTO();
        dto.setRegistrarLoteInicial(true);
        Insumo insumo = new Insumo();
        insumo.setId(42L);
        when(insumoService.salvar(dto)).thenReturn(insumo);
        when(loteService.registrarEntrada(any())).thenThrow(new RegraNegocioException("Validade inválida"));

        assertThrows(RegraNegocioException.class,
                () -> new CadastroInsumoService(insumoService, loteService).salvar(dto));
    }
}
