package com.hvs.ws.back.app.command.usuario;

public record UpdateUsuarioCommand(Long id,
                                   String uuid,
                                   String status,
                                   String login,
                                   String senha,
                                   String nome,
                                   String role) {

    public static UpdateUsuarioCommand from(final Long aId,
                                            final UpdateUsuarioCommand aInput) {

        return new UpdateUsuarioCommand(
                aId,
                null,
                aInput.status,
                aInput.login,
                aInput.senha,
                aInput.nome,
                aInput.role);
    }

    public static UpdateUsuarioCommand from(final String aUuid,
                                            final UpdateUsuarioCommand aInput) {

        return new UpdateUsuarioCommand(
                null,
                aUuid,
                aInput.status,
                aInput.login,
                aInput.senha,
                aInput.nome,
                aInput.role);
    }
}
