package com.validachef.enums;

public enum TipoEstabelecimento {
    RESTAURANTE("Restaurante"),
    DARK_KITCHEN("Dark Kitchen"),
    COZINHA_INDUSTRIAL("Cozinha Industrial"),
    CONFEITARIA_PADARIA("Confeitaria / Padaria"),
    BAR_CAFETERIA("Bar / Cafeteria");

    private final String descricao;

    TipoEstabelecimento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
