package com.validachef.enums;

public enum TipoMovimentacao {
    ENTRADA("Entrada de lote"),
    SAIDA_CONSUMO("Saída para produção"),
    DESCARTE_VENCIMENTO("Descarte por vencimento"),
    AJUSTE_INVENTARIO("Ajuste de inventário");

    private final String descricao;

    TipoMovimentacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
