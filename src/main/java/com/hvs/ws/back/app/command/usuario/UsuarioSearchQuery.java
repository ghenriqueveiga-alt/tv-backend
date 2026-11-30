package com.hvs.ws.back.app.command.usuario;

public record UsuarioSearchQuery(String search,
                                 int page,
                                 int size,
                                 String sort,
                                 String direction) {

    public static UsuarioSearchQuery from(final String search,
                                          final int page,
                                          final int size,
                                          final String sort,
                                          final String direction) {

        return new UsuarioSearchQuery(
                search,
                page,
                size,
                sort,
                direction);
    }
}
