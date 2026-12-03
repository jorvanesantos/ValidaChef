package com.validachef.enums;

public enum CategoriaInsumo {
    PROTEINA("Proteína"),
    HORTIFRUTI("Hortifrúti"),
    LATICINIO("Laticínio"),
    SECO_GRAO("Secos e Grãos"),
    TEMPERO_CONDIMENTO("Temperos e Condimentos"),
    BEBIDA("Bebida"),
    EMBALAGEM("Embalagem"),
    OUTROS("Outros");

    private final String descricao;

    CategoriaInsumo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
