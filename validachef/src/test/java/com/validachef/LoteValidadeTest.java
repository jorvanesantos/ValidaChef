package com.validachef;

import com.validachef.entity.Lote;
import com.validachef.enums.StatusValidade;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoteValidadeTest {

    @Test
    void deveCalcularStatusVencidoQuandoDataValidadePassou() {
        LocalDate hoje = LocalDate.of(2026, 5, 10);
        Lote lote = criarLoteComValidade(hoje.minusDays(1), new BigDecimal("5.000"));

        assertEquals(StatusValidade.VENCIDO, lote.calcularStatusValidade(hoje, 5));
    }

    @Test
    void deveCalcularStatusVenceHojeQuandoValidadeIgualDataAtual() {
        LocalDate hoje = LocalDate.of(2026, 5, 10);
        Lote lote = criarLoteComValidade(hoje, new BigDecimal("2.000"));

        assertEquals(StatusValidade.VENCE_HOJE, lote.calcularStatusValidade(hoje, 5));
    }

    @Test
    void deveCalcularStatusProximoDoVencimentoDentroDaJanelaDeAlerta() {
        LocalDate hoje = LocalDate.of(2026, 5, 10);
        Lote lote = criarLoteComValidade(hoje.plusDays(3), new BigDecimal("10.000"));

        assertEquals(StatusValidade.PROXIMO_DO_VENCIMENTO, lote.calcularStatusValidade(hoje, 5));
    }

    @Test
    void deveCalcularStatusDentroDoPrazoQuandoValidadeAcimaDoAlerta() {
        LocalDate hoje = LocalDate.of(2026, 5, 10);
        Lote lote = criarLoteComValidade(hoje.plusDays(12), new BigDecimal("10.000"));

        assertEquals(StatusValidade.DENTRO_DO_PRAZO, lote.calcularStatusValidade(hoje, 5));
    }

    @Test
    void deveCalcularStatusEsgotadoQuandoQuantidadeAtualZerada() {
        LocalDate hoje = LocalDate.of(2026, 5, 10);
        Lote lote = criarLoteComValidade(hoje.plusDays(12), BigDecimal.ZERO);

        assertEquals(StatusValidade.ESGOTADO, lote.calcularStatusValidade(hoje, 5));
    }

    private Lote criarLoteComValidade(LocalDate validade, BigDecimal quantidadeAtual) {
        Lote lote = new Lote();
        lote.setCodigoLote("LOTE-001");
        lote.setQuantidadeInicial(new BigDecimal("10.000"));
        lote.setQuantidadeAtual(quantidadeAtual);
        lote.setDataEntrada(validade.minusDays(15));
        lote.setDataValidade(validade);
        return lote;
    }
}
