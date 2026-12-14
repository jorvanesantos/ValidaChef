package com.validachef.dto;

import com.validachef.enums.CategoriaInsumo;
import com.validachef.enums.UnidadeMedida;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class InsumoFormDTO {

    private Long id;

    @NotBlank(message = "O nome do insumo é obrigatório.")
    @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres.")
    private String nome;

    @NotNull(message = "A categoria é obrigatória.")
    private CategoriaInsumo categoria;

    @NotNull(message = "A unidade de medida é obrigatória.")
    private UnidadeMedida unidadeMedida;

    @NotNull(message = "O estoque mínimo é obrigatório.")
    @DecimalMin(value = "0.000", message = "O estoque mínimo não pode ser negativo.")
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    private String descricao;

    private boolean registrarLoteInicial;

    @Valid
    private LoteInicialFormDTO loteInicial = new LoteInicialFormDTO();

    @AssertTrue(message = "Informe número do lote, quantidade, data de entrada e data de validade para registrar o estoque inicial.")
    public boolean isLoteInicialCompleto() {
        return !registrarLoteInicial || (id == null && loteInicial != null
                && loteInicial.getNumeroLote() != null && !loteInicial.getNumeroLote().isBlank()
                && loteInicial.getQuantidadeInicial() != null
                && loteInicial.getDataEntrada() != null && loteInicial.getDataValidade() != null);
    }

    public boolean isRegistrarLoteInicial() {
        return registrarLoteInicial;
    }

    public void setRegistrarLoteInicial(boolean registrarLoteInicial) {
        this.registrarLoteInicial = registrarLoteInicial;
    }

    public LoteInicialFormDTO getLoteInicial() {
        return loteInicial;
    }

    public void setLoteInicial(LoteInicialFormDTO loteInicial) {
        this.loteInicial = loteInicial;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public CategoriaInsumo getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaInsumo categoria) {
        this.categoria = categoria;
    }

    public UnidadeMedida getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(UnidadeMedida unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public BigDecimal getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(BigDecimal estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
