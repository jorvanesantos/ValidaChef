package com.validachef.dto;

import com.validachef.entity.Movimentacao;

import java.util.List;

public class DashboardResumoDTO {

    private final int totalInsumos;
    private final int insumosAbaixoMinimoCount;
    private final long lotesVencidosCount;
    private final long lotesProximosCount;
    private final List<LoteValidadeResumoDTO> lotesEmAlerta;
    private final List<ResumoEstoqueInsumoDTO> insumosAbaixoMinimo;
    private final List<Movimentacao> movimentacoesRecentes;

    public DashboardResumoDTO(int totalInsumos,
                              int insumosAbaixoMinimoCount,
                              long lotesVencidosCount,
                              long lotesProximosCount,
                              List<LoteValidadeResumoDTO> lotesEmAlerta,
                              List<ResumoEstoqueInsumoDTO> insumosAbaixoMinimo,
                              List<Movimentacao> movimentacoesRecentes) {
        this.totalInsumos = totalInsumos;
        this.insumosAbaixoMinimoCount = insumosAbaixoMinimoCount;
        this.lotesVencidosCount = lotesVencidosCount;
        this.lotesProximosCount = lotesProximosCount;
        this.lotesEmAlerta = lotesEmAlerta;
        this.insumosAbaixoMinimo = insumosAbaixoMinimo;
        this.movimentacoesRecentes = movimentacoesRecentes;
    }

    public int getTotalInsumos() {
        return totalInsumos;
    }

    public int getInsumosAbaixoMinimoCount() {
        return insumosAbaixoMinimoCount;
    }

    public long getLotesVencidosCount() {
        return lotesVencidosCount;
    }

    public long getLotesProximosCount() {
        return lotesProximosCount;
    }

    public List<LoteValidadeResumoDTO> getLotesEmAlerta() {
        return lotesEmAlerta;
    }

    public List<ResumoEstoqueInsumoDTO> getInsumosAbaixoMinimo() {
        return insumosAbaixoMinimo;
    }

    public List<Movimentacao> getMovimentacoesRecentes() {
        return movimentacoesRecentes;
    }
}
