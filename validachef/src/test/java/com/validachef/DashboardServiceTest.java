package com.validachef;

import com.validachef.dto.DashboardResumoDTO;
import com.validachef.dto.LoteValidadeResumoDTO;
import com.validachef.entity.Lote;
import com.validachef.service.DashboardService;
import com.validachef.service.InsumoService;
import com.validachef.service.LoteService;
import com.validachef.service.MovimentacaoService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceTest {

    @Test
    void deveContarLotesPorValidadeEManterAlertasOrdenados() {
        InsumoService insumoService = mock(InsumoService.class);
        LoteService loteService = mock(LoteService.class);
        MovimentacaoService movimentacaoService = mock(MovimentacaoService.class);
        DashboardService service = new DashboardService(insumoService, loteService, movimentacaoService);
        LocalDate hoje = LocalDate.now();
        LoteValidadeResumoDTO vencido = criarResumo(hoje, -1);
        LoteValidadeResumoDTO hojeResumo = criarResumo(hoje, 0);
        LoteValidadeResumoDTO proximo = criarResumo(hoje, 5);
        LoteValidadeResumoDTO noPrazo = criarResumo(hoje, 6);
        when(loteService.listarLotesDisponiveis()).thenReturn(List.of(vencido, hojeResumo, proximo, noPrazo));

        DashboardResumoDTO resumo = service.montarResumoOperacional();

        assertEquals(1, resumo.getLotesVencidosCount());
        assertEquals(2, resumo.getLotesProximosCount());
        assertEquals(1, resumo.getLotesNoPrazoCount());
        assertEquals(4, resumo.getTotalLotesCount());
        assertEquals(25.0, resumo.getPercentualVencidos());
        assertEquals(75.0, resumo.getPercentualVencidosEProximos());
        assertEquals(List.of(vencido, hojeResumo, proximo), resumo.getLotesEmAlerta());
        assertEquals(List.of(vencido, hojeResumo, proximo, noPrazo), resumo.getLotesDisponiveis());
    }

    @Test
    void deveTratarEstoqueSemLotesSemDivisaoPorZero() {
        DashboardService service = new DashboardService(
                mock(InsumoService.class), mock(LoteService.class), mock(MovimentacaoService.class));

        DashboardResumoDTO resumo = service.montarResumoOperacional();

        assertEquals(0, resumo.getTotalLotesCount());
        assertEquals(0.0, resumo.getPercentualVencidos());
        assertEquals(0.0, resumo.getPercentualVencidosEProximos());
        assertEquals(List.of(), resumo.getLotesEmAlerta());
    }

    private LoteValidadeResumoDTO criarResumo(LocalDate hoje, int dias) {
        Lote lote = new Lote();
        lote.setDataValidade(hoje.plusDays(dias));
        lote.setQuantidadeDisponivel(BigDecimal.ONE);
        return new LoteValidadeResumoDTO(lote, hoje, 5);
    }
}
