package com.validachef.dto;

import com.validachef.entity.Insumo;

import java.math.BigDecimal;

public class ResumoEstoqueInsumoDTO {

    private final Insumo insumo;
    private final BigDecimal estoqueAtual;
    private final boolean abaixoDoMinimo;

    public ResumoEstoqueInsumoDTO(Insumo insumo, BigDecimal estoqueAtual) {
        this.insumo = insumo;
        this.estoqueAtual = estoqueAtual != null ? estoqueAtual : BigDecimal.ZERO;
        BigDecimal minimo = insumo.getEstoqueMinimo() != null ? insumo.getEstoqueMinimo() : BigDecimal.ZERO;
        this.abaixoDoMinimo = this.estoqueAtual.compareTo(minimo) < 0;
    }

    public Insumo getInsumo() {
        return insumo;
    }

    public BigDecimal getEstoqueAtual() {
        return estoqueAtual;
    }

    public boolean isAbaixoDoMinimo() {
        return abaixoDoMinimo;
    }
}
