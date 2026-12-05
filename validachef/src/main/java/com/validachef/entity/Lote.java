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
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(
    name = "lote",
    indexes = {
        @Index(name = "idx_lote_insumo", columnList = "insumo_id"),
        @Index(name = "idx_lote_validade", columnList = "data_validade"),
        @Index(name = "idx_lote_pvps", columnList = "insumo_id, data_validade, quantidade_disponivel")
    }
)
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O insumo do lote é obrigatório.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "insumo_id", nullable = false)
    private Insumo insumo;

    @Size(max = 60, message = "O número do lote deve ter no máximo 60 caracteres.")
    @Column(name = "numero_lote", length = 60)
    private String numeroLote;

    @NotNull(message = "A quantidade inicial é obrigatória.")
    @DecimalMin(value = "0.001", message = "A quantidade inicial deve ser maior que zero.")
    @Column(name = "quantidade_inicial", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeInicial;

    @NotNull(message = "A quantidade disponível é obrigatória.")
    @DecimalMin(value = "0.000", message = "A quantidade disponível não pode ser negativa.")
    @Column(name = "quantidade_disponivel", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeDisponivel;

    @NotNull(message = "O custo unitário é obrigatório.")
    @DecimalMin(value = "0.00", message = "O custo unitário não pode ser negativo.")
    @Column(name = "custo_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal custoUnitario = BigDecimal.ZERO;

    @NotNull(message = "A data de entrada é obrigatória.")
    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @NotNull(message = "A data de validade é obrigatória.")
    @Column(name = "data_validade", nullable = false)
    private LocalDate dataValidade;

    @Size(max = 120, message = "O nome do fornecedor deve ter no máximo 120 caracteres.")
    @Column(length = 120)
    private String fornecedor;

    @Size(max = 100, message = "O local de armazenamento deve ter no máximo 100 caracteres.")
    @Column(name = "local_armazenamento", length = 100)
    private String localArmazenamento;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @OneToMany(mappedBy = "lote", fetch = FetchType.LAZY)
    private List<Movimentacao> movimentacoes = new ArrayList<>();

    public Lote() {
    }

    @PrePersist
    protected void aoCriar() {
        if (this.dataCriacao == null) {
            this.dataCriacao = LocalDateTime.now();
        }
        if (this.dataEntrada == null) {
            this.dataEntrada = LocalDate.now();
        }
        if (this.quantidadeDisponivel == null && this.quantidadeInicial != null) {
            this.quantidadeDisponivel = this.quantidadeInicial;
        }
        if (this.custoUnitario == null) {
            this.custoUnitario = BigDecimal.ZERO;
        }
    }

    public long calcularDiasParaVencimento(LocalDate dataReferencia) {
        LocalDate referencia = dataReferencia != null ? dataReferencia : LocalDate.now();
        return ChronoUnit.DAYS.between(referencia, this.dataValidade);
    }

    public StatusValidade calcularStatusValidade(LocalDate dataReferencia, int diasAlerta) {
        if (this.quantidadeDisponivel == null || this.quantidadeDisponivel.compareTo(BigDecimal.ZERO) <= 0) {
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

    public Insumo getInsumo() {
        return insumo;
    }

    public void setInsumo(Insumo insumo) {
        this.insumo = insumo;
    }

    public String getNumeroLote() {
        return numeroLote;
    }

    public void setNumeroLote(String numeroLote) {
        this.numeroLote = numeroLote;
    }

    public BigDecimal getQuantidadeInicial() {
        return quantidadeInicial;
    }

    public void setQuantidadeInicial(BigDecimal quantidadeInicial) {
        this.quantidadeInicial = quantidadeInicial;
    }

    public BigDecimal getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(BigDecimal quantidadeDisponivel) {
        this.quantidadeDisponivel = quantidadeDisponivel;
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

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public List<Movimentacao> getMovimentacoes() {
        return movimentacoes;
    }

    public void setMovimentacoes(List<Movimentacao> movimentacoes) {
        this.movimentacoes = movimentacoes;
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
