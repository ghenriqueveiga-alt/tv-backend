package com.hvs.ws.back.app.command.usuario;

public record DeleteUsuarioCommand(Long id,
                                   String uuid) {

    public static DeleteUsuarioCommand from(final Long aId) {

        return new DeleteUsuarioCommand(aId, null);
    }

    public static DeleteUsuarioCommand from(final String aUuid) {

        return new DeleteUsuarioCommand(null, aUuid);
    }
}
