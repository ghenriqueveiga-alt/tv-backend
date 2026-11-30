package com.hvs.ws.back.app.command.usuario;

public record ReadUsuarioCommand(Long id,
                                 String uuid) {

    public static ReadUsuarioCommand from(final Long aId) {

        return new ReadUsuarioCommand(aId, null);
    }

    public static ReadUsuarioCommand from(final String aUuid) {

        return new ReadUsuarioCommand(null, aUuid);
    }
}
