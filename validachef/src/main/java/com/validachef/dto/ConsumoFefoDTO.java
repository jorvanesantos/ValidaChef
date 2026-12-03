package com.validachef.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ConsumoFefoDTO {

    @NotNull(message = "Selecione o insumo para consumo.")
    private Long insumoId;

    @NotNull(message = "A quantidade consumida é obrigatória.")
    @DecimalMin(value = "0.001", message = "A quantidade consumida deve ser maior que zero.")
    private BigDecimal quantidade;

    @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.")
    private String motivo;

    public Long getInsumoId() {
        return insumoId;
    }

    public void setInsumoId(Long insumoId) {
        this.insumoId = insumoId;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
