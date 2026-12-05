package com.validachef.enums;

public enum TipoMovimentacao {
    ENTRADA("Entrada de lote"),
    SAIDA("Saída para produção"),
    DESCARTE("Descarte por vencimento"),
    AJUSTE("Ajuste de inventário");

    private final String descricao;

    TipoMovimentacao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
