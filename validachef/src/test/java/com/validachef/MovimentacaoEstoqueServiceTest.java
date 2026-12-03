package com.validachef;

import com.validachef.dto.ConsumoFefoDTO;
import com.validachef.dto.MovimentacaoFormDTO;
import com.validachef.entity.Insumo;
import com.validachef.entity.Lote;
import com.validachef.entity.MovimentacaoEstoque;
import com.validachef.enums.TipoMovimentacao;
import com.validachef.repository.LoteRepository;
import com.validachef.repository.MovimentacaoEstoqueRepository;
import com.validachef.service.LoteService;
import com.validachef.service.MovimentacaoEstoqueService;
import com.validachef.service.RegraNegocioException;
import com.validachef.service.UsuarioAutenticadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimentacaoEstoqueServiceTest {

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;

    @Mock
    private LoteRepository loteRepository;

    @Mock
    private LoteService loteService;

    @Mock
    private UsuarioAutenticadoService usuarioAutenticadoService;

    private MovimentacaoEstoqueService service;

    @BeforeEach
    void setUp() {
        service = new MovimentacaoEstoqueService(
                movimentacaoRepository,
                loteRepository,
                loteService,
                usuarioAutenticadoService
        );
    }

    @Test
    void deveBloquearConsumoDeLoteVencido() {
        Lote loteVencido = criarLote(1L, "L-01", new BigDecimal("5.000"), LocalDate.now().minusDays(1));
        when(loteService.buscarPorId(1L)).thenReturn(loteVencido);

        MovimentacaoFormDTO dto = new MovimentacaoFormDTO();
        dto.setLoteId(1L);
        dto.setTipo(TipoMovimentacao.SAIDA_CONSUMO);
        dto.setQuantidade(new BigDecimal("1.000"));

        assertThrows(RegraNegocioException.class, () -> service.registrarMovimentacao(dto));
    }

    @Test
    void deveConsumirLotesNaOrdemFefoIgnorandoVencidos() {
        Lote vencido = criarLote(1L, "L-VENCIDO", new BigDecimal("4.000"), LocalDate.now().minusDays(2));
        Lote maisProximo = criarLote(2L, "L-PROXIMO", new BigDecimal("3.000"), LocalDate.now().plusDays(2));
        Lote maisDistante = criarLote(3L, "L-DISTANTE", new BigDecimal("5.000"), LocalDate.now().plusDays(10));

        when(usuarioAutenticadoService.getRestauranteIdAtual()).thenReturn(99L);
        when(loteRepository.findLotesDisponiveisPorInsumoFefo(99L, 10L))
                .thenReturn(List.of(vencido, maisProximo, maisDistante));
        when(movimentacaoRepository.save(any(MovimentacaoEstoque.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ConsumoFefoDTO dto = new ConsumoFefoDTO();
        dto.setInsumoId(10L);
        dto.setQuantidade(new BigDecimal("4.500"));
        dto.setMotivo("Preparo do almoço");

        service.registrarConsumoFefo(dto);

        assertEquals(0, new BigDecimal("4.000").compareTo(vencido.getQuantidadeAtual()));
        assertEquals(0, BigDecimal.ZERO.compareTo(maisProximo.getQuantidadeAtual()));
        assertEquals(0, new BigDecimal("3.500").compareTo(maisDistante.getQuantidadeAtual()));
        verify(movimentacaoRepository, times(2)).save(any(MovimentacaoEstoque.class));
    }

    private Lote criarLote(Long id, String codigo, BigDecimal saldo, LocalDate validade) {
        Insumo insumo = new Insumo();
        insumo.setId(10L);
        insumo.setNome("Peito de Frango");

        Lote lote = new Lote();
        lote.setId(id);
        lote.setInsumo(insumo);
        lote.setCodigoLote(codigo);
        lote.setQuantidadeInicial(saldo);
        lote.setQuantidadeAtual(saldo);
        lote.setDataEntrada(LocalDate.now().minusDays(5));
        lote.setDataValidade(validade);
        lote.setAtivo(true);
        return lote;
    }
}
