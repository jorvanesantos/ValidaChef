package com.validachef.enums;

public enum PerfilUsuario {
    ADMIN_GERAL("Administrador geral"),
    ADMIN("Administrador"),
    FUNCIONARIO("Funcionário");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
