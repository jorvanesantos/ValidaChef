package com.validachef.dto;

import com.validachef.entity.Lote;
import com.validachef.enums.StatusValidade;

import java.time.LocalDate;

public class LoteValidadeResumoDTO {

    private final Lote lote;
    private final long diasParaVencimento;
    private final StatusValidade statusValidade;

    public LoteValidadeResumoDTO(Lote lote, LocalDate dataReferencia, int diasAlerta) {
        this.lote = lote;
        this.diasParaVencimento = lote.calcularDiasParaVencimento(dataReferencia);
        this.statusValidade = lote.calcularStatusValidade(dataReferencia, diasAlerta);
    }

    public Lote getLote() {
        return lote;
    }

    public long getDiasParaVencimento() {
        return diasParaVencimento;
    }

    public StatusValidade getStatusValidade() {
        return statusValidade;
    }

    public String getDescricaoPrazo() {
        if (diasParaVencimento < 0) {
            return "Há " + Math.abs(diasParaVencimento) + " dia(s)";
        }
        if (diasParaVencimento == 0) {
            return "Vence hoje";
        }
        return "Em " + diasParaVencimento + " dia(s)";
    }
}
