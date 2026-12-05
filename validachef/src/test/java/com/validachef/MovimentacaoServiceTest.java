package com.validachef;

import com.validachef.dto.ConsumoValidadeDTO;
import com.validachef.dto.MovimentacaoFormDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Lote;
import com.validachef.entity.Movimentacao;
import com.validachef.entity.Restaurante;
import com.validachef.entity.Usuario;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.repository.LoteRepository;
import com.validachef.repository.MovimentacaoRepository;
import com.validachef.service.LoteService;
import com.validachef.service.MovimentacaoService;
import com.validachef.service.RegraNegocioException;
import com.validachef.service.UsuarioAutenticadoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    private MovimentacaoRepository movimentacaoRepository;

    @Mock
    private LoteRepository loteRepository;

    @Mock
    private LoteService loteService;

    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;

    private MovimentacaoService service;

    @BeforeEach
    void setUp() {
        service = new MovimentacaoService(
                movimentacaoRepository,
                loteRepository,
                loteService,
                usuarioAutenticadoService
        );
    }

    @Test
    void deveBloquearSaidaDeLoteVencido() {
        Lote loteVencido = criarLote(1L, "L-01", new BigDecimal("5.000"), LocalDate.now().minusDays(1));
        when(loteService.buscarPorId(1L)).thenReturn(loteVencido);

        MovimentacaoFormDTO dto = new MovimentacaoFormDTO();
        dto.setLoteId(1L);
        dto.setTipo(TipoMovimentacao.SAIDA);
        dto.setQuantidade(new BigDecimal("1.000"));

        assertThrows(RegraNegocioException.class, () -> service.registrarMovimentacao(dto));
    }

    @Test
    void deveExigirMotivoParaDescarteManual() {
        Lote lote = criarLote(1L, "L-01", new BigDecimal("5.000"), LocalDate.now().minusDays(1));
        when(loteService.buscarPorId(1L)).thenReturn(lote);

        MovimentacaoFormDTO dto = new MovimentacaoFormDTO();
        dto.setLoteId(1L);
        dto.setTipo(TipoMovimentacao.DESCARTE);
        dto.setQuantidade(new BigDecimal("1.000"));
        dto.setMotivo("   ");

        assertThrows(RegraNegocioException.class, () -> service.registrarMovimentacao(dto));
    }

    @Test
    void deveExigirMotivoParaDescarteIntegral() {
        assertThrows(RegraNegocioException.class, () -> service.descartarLote(1L, "  "));
        verifyNoInteractions(loteService, loteRepository, movimentacaoRepository);
    }

    @Test
    void deveRegistrarMotivoInformadoNoDescarteIntegral() {
        Lote lote = criarLote(1L, "L-01", new BigDecimal("5.000"), LocalDate.now().plusDays(2));
        when(loteService.buscarPorId(1L)).thenReturn(lote);
        when(usuarioAutenticadoService.getUsuarioAtualOpcional()).thenReturn(Optional.empty());
        when(movimentacaoRepository.save(any(Movimentacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Movimentacao movimentacao = service.descartarLote(1L, " Perda operacional ");

        assertEquals("Perda operacional", movimentacao.getMotivo());
        assertEquals(0, BigDecimal.ZERO.compareTo(lote.getQuantidadeDisponivel()));
        verify(loteRepository).save(lote);
    }

    @Test
    void deveConsumirLotesNaOrdemDeValidadeIgnorandoVencidos() {
        Lote vencido = criarLote(1L, "L-VENCIDO", new BigDecimal("4.000"), LocalDate.now().minusDays(2));
        Lote maisProximo = criarLote(2L, "L-PROXIMO", new BigDecimal("3.000"), LocalDate.now().plusDays(2));
        Lote maisDistante = criarLote(3L, "L-DISTANTE", new BigDecimal("5.000"), LocalDate.now().plusDays(10));

        Usuario usuario = new Usuario();
        usuario.setId(7L);
        usuario.setNome("Chef Responsável");

        when(usuarioAutenticadoService.getRestauranteIdAtual()).thenReturn(99L);
        when(usuarioAutenticadoService.getUsuarioAtualOpcional()).thenReturn(Optional.of(usuario));
        when(loteRepository.findLotesDisponiveisPorInsumoOrdenadosPorValidade(99L, 10L))
                .thenReturn(List.of(vencido, maisProximo, maisDistante));
        when(movimentacaoRepository.save(any(Movimentacao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ConsumoValidadeDTO dto = new ConsumoValidadeDTO();
        dto.setInsumoId(10L);
        dto.setQuantidade(new BigDecimal("4.500"));
        dto.setMotivo("Preparo do almoço");

        service.registrarSaidaPorValidade(dto);

        assertEquals(0, new BigDecimal("4.000").compareTo(vencido.getQuantidadeDisponivel()));
        assertEquals(0, BigDecimal.ZERO.compareTo(maisProximo.getQuantidadeDisponivel()));
        assertEquals(0, new BigDecimal("3.500").compareTo(maisDistante.getQuantidadeDisponivel()));
        verify(movimentacaoRepository, times(2)).save(any(Movimentacao.class));
    }

    @Test
    void deveLimitarConsultaDeMovimentacoesRecentes() {
        when(usuarioAutenticadoService.getRestauranteIdAtual()).thenReturn(99L);
        when(movimentacaoRepository.findRecentesPorRestaurante(eq(99L), any(Pageable.class)))
                .thenReturn(List.of());

        service.listarRecentes(6);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(movimentacaoRepository).findRecentesPorRestaurante(eq(99L), pageableCaptor.capture());
        assertEquals(6, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void naoDeveConsultarMovimentacoesRecentesComLimiteNaoPositivo() {
        Assertions.assertTrue(service.listarRecentes(0).isEmpty());
        verifyNoInteractions(usuarioAutenticadoService, movimentacaoRepository);
    }

    private Lote criarLote(Long id, String numero, BigDecimal saldo, LocalDate validade) {
        Restaurante restaurante = new Restaurante();
        restaurante.setId(99L);
        restaurante.setNome("Cozinha Teste");

        Insumo insumo = new Insumo();
        insumo.setId(10L);
        insumo.setNome("Peito de Frango");
        insumo.setRestaurante(restaurante);
        insumo.setAtivo(true);

        Lote lote = new Lote();
        lote.setId(id);
        lote.setInsumo(insumo);
        lote.setNumeroLote(numero);
        lote.setQuantidadeInicial(saldo);
        lote.setQuantidadeDisponivel(saldo);
        lote.setCustoUnitario(new BigDecimal("20.00"));
        lote.setDataEntrada(LocalDate.now().minusDays(5));
        lote.setDataValidade(validade);
        return lote;
    }
}
