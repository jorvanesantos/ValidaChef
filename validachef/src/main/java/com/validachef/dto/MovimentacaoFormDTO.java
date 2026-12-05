package com.validachef.dto;

import com.validachef.enums.TipoMovimentacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class MovimentacaoFormDTO {

    @NotNull(message = "Selecione o lote.")
    private Long loteId;

    @NotNull(message = "Informe o tipo de movimentação.")
    private TipoMovimentacao tipo;

    @NotNull(message = "A quantidade é obrigatória.")
    @DecimalMin(value = "0.001", message = "A quantidade deve ser maior que zero.")
    private BigDecimal quantidade;

    @Size(max = 255, message = "O motivo deve ter no máximo 255 caracteres.")
    private String motivo;

    @Size(max = 1000, message = "A observação deve ter no máximo 1000 caracteres.")
    private String observacao;

    public Long getLoteId() {
        return loteId;
    }

    public void setLoteId(Long loteId) {
        this.loteId = loteId;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacao tipo) {
        this.tipo = tipo;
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

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
