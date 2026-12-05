package com.validachef.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LoteFormDTO {

    @NotNull(message = "Selecione o insumo do lote.")
    private Long insumoId;

    @NotBlank(message = "O número do lote é obrigatório.")
    @Size(max = 60, message = "O número do lote deve ter no máximo 60 caracteres.")
    private String numeroLote;

    @Size(max = 120, message = "O nome do fornecedor deve ter no máximo 120 caracteres.")
    private String fornecedor;

    @Size(max = 100, message = "O local de armazenamento deve ter no máximo 100 caracteres.")
    private String localArmazenamento;

    @NotNull(message = "A quantidade inicial é obrigatória.")
    @DecimalMin(value = "0.001", message = "A quantidade inicial deve ser maior que zero.")
    private BigDecimal quantidadeInicial;

    @DecimalMin(value = "0.00", message = "O custo unitário não pode ser negativo.")
    private BigDecimal custoUnitario = BigDecimal.ZERO;

    @NotNull(message = "A data de entrada é obrigatória.")
    private LocalDate dataEntrada = LocalDate.now();

    @NotNull(message = "A data de validade é obrigatória.")
    private LocalDate dataValidade;

    public Long getInsumoId() {
        return insumoId;
    }

    public void setInsumoId(Long insumoId) {
        this.insumoId = insumoId;
    }

    public String getNumeroLote() {
        return numeroLote;
    }

    public void setNumeroLote(String numeroLote) {
        this.numeroLote = numeroLote;
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public String getLocalArmazenamento() {
        return localArmazenamento;
    }

    public void setLocalArmazenamento(String localArmazenamento) {
        this.localArmazenamento = localArmazenamento;
    }

    public BigDecimal getQuantidadeInicial() {
        return quantidadeInicial;
    }

    public void setQuantidadeInicial(BigDecimal quantidadeInicial) {
        this.quantidadeInicial = quantidadeInicial;
    }

    public BigDecimal getCustoUnitario() {
        return custoUnitario;
    }

    public void setCustoUnitario(BigDecimal custoUnitario) {
        this.custoUnitario = custoUnitario;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public void setDataValidade(LocalDate dataValidade) {
        this.dataValidade = dataValidade;
    }
}
