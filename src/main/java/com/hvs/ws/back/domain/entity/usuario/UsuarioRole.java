package com.hvs.ws.back.domain.entity.usuario;

public enum UsuarioRole {

    ADMIN("admin"),
    USER("user");

    private final String value;

    UsuarioRole(String aValue) {
        this.value = aValue;
    }

    public static UsuarioRole findByValue(String aValue) {
        if (aValue != null) {
            for (UsuarioRole role : values()) {
                if (aValue.equalsIgnoreCase(role.getValue())) {
                    return role;
                }
            }
        }
        return null;
    }

    public String getValue() { return value; }
}
