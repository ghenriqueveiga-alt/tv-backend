package com.hvs.ws.back.app.command.usuario;

public record ReadAllUsuarioCommand(UsuarioSearchQuery usuarioSearchQuery) {

    public static ReadAllUsuarioCommand from(final UsuarioSearchQuery aUsuarioSearchQuery) {

        return new ReadAllUsuarioCommand(aUsuarioSearchQuery);
    }
}
