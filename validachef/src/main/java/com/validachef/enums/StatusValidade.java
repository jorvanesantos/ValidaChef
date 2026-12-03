package com.validachef.enums;

public enum StatusValidade {
    VENCIDO("Vencido"),
    VENCE_HOJE("Vence hoje"),
    PROXIMO_DO_VENCIMENTO("Próximo do vencimento"),
    DENTRO_DO_PRAZO("Dentro do prazo"),
    ESGOTADO("Esgotado");

    private final String descricao;

    StatusValidade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
