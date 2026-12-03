package com.validachef.enums;

public enum UnidadeMedida {
    KG("kg", "Quilograma"),
    G("g", "Grama"),
    L("L", "Litro"),
    ML("mL", "Mililitro"),
    UNIDADE("un", "Unidade"),
    CAIXA("cx", "Caixa"),
    PACOTE("pct", "Pacote");

    private final String sigla;
    private final String descricao;

    UnidadeMedida(String sigla, String descricao) {
        this.sigla = sigla;
        this.descricao = descricao;
    }

    public String getSigla() {
        return sigla;
    }

    public String getDescricao() {
        return descricao;
    }
}
