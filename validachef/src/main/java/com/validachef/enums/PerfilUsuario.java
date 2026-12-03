package com.validachef.enums;

public enum PerfilUsuario {
    ADMIN_RESTAURANTE("Administrador do Restaurante"),
    OPERADOR_COZINHA("Operador de Cozinha");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
