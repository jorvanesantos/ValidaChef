package com.validachef.entity;

import com.validachef.enums.StatusValidade;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

@Entity
@Table(
    name = "lotes",
    uniqueConstraints = @UniqueConstraint(name = "uk_lote_codigo_insumo", columnNames = {"codigo_lote", "insumo_id"}),
    indexes = @Index(name = "idx_lote_validade", columnList = "data_validade")
)
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O código do lote é obrigatório.")
    @Size(max = 60, message = "O código do lote deve ter no máximo 60 caracteres.")
    @Column(name = "codigo_lote", nullable = false, length = 60)
    private String codigoLote;

    @NotNull(message = "O insumo do lote é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Insumo insumo;

    @Size(max = 120, message = "O nome do fornecedor deve ter no máximo 120 caracteres.")
    @Column(length = 120)
    private String fornecedor;

    @Size(max = 100, message = "O local de armazenamento deve ter no máximo 100 caracteres.")
    @Column(name = "local_armazenamento", length = 100)
    private String localArmazenamento;

    @NotNull(message = "A quantidade inicial é obrigatória.")
    @DecimalMin(value = "0.001", message = "A quantidade inicial deve ser maior que zero.")
    @Column(name = "quantidade_inicial", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeInicial;

    @NotNull(message = "A quantidade atual é obrigatória.")
    @DecimalMin(value = "0.000", message = "A quantidade atual não pode ser negativa.")
    @Column(name = "quantidade_atual", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeAtual;

    @NotNull(message = "A data de entrada é obrigatória.")
    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @NotNull(message = "A data de validade é obrigatória.")
    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    @Size(max = 500, message = "As observações devem ter no máximo 500 caracteres.")
    @Column(length = 500)
    private String observacoes;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    public Lote() {
    }

    @PrePersist
    protected void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
        if (this.dataEntrada == null) {
            this.dataEntrada = LocalDate.now();
        }
        if (this.quantidadeAtual == null && this.quantidadeInicial != null) {
            this.quantidadeAtual = this.quantidadeInicial;
        }
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public long calcularDiasParaVencimento(LocalDate dataReferencia) {
        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();
        return ChronoUnit.DAYS.between(referencia, this.dataValidade);
    }

    public StatusValidade calcularStatusValidade(LocalDate dataReferencia, int diasAlerta) {
        if (this.quantidadeAtual == null || this.quantidadeAtual.compareTo(BigDecimal.ZERO) <= 0) {
            return StatusValidade.ESGOTADO;
        }
        long diasRestantes = calcularDiasParaVencimento(dataReferencia);
        if (diasRestantes < 0) {
            return StatusValidade.VENCIDO;
        }
        if (diasRestantes == 0) {
            return StatusValidade.VENCE_HOJE;
        }
        if (diasRestantes <= diasAlerta) {
            return StatusValidade.PROXIMO_DO_VENCIMENTO;
        }
        return StatusValidade.DENTRO_DO_PRAZO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoLote() {
        return codigoLote;
    }

    public void setCodigoLote(String codigoLote) {
        this.codigoLote = codigoLote;
    }

    public Insumo getInsumo() {
        return insumo;
    }

    public void setInsumo(Insumo insumo) {
        this.insumo = insumo;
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

    public BigDecimal getQuantidadeAtual() {
        return quantidadeAtual;
    }

    public void setQuantidadeAtual(BigDecimal quantidadeAtual) {
        this.quantidadeAtual = quantidadeAtual;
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

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Lote lote)) return false;
        return id != null && Objects.equals(id, lote.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
