package com.hvs.ws.back.app.command.usuario;

public record PatchUsuarioCommand(Long id,
                                  String uuid,
                                  String status,
                                  String login,
                                  String senha,
                                  String nome,
                                  String role) {

    public static PatchUsuarioCommand from(final Long aId,
                                           final PatchUsuarioCommand aInput) {

        return new PatchUsuarioCommand(
                aId,
                null,
                aInput.status,
                aInput.login,
                aInput.senha,
                aInput.nome,
                aInput.role);
    }

    public static PatchUsuarioCommand from(final String aUuid,
                                           final PatchUsuarioCommand aInput) {

        return new PatchUsuarioCommand(
                null,
                aUuid,
                aInput.status,
                aInput.login,
                aInput.senha,
                aInput.nome,
                aInput.role);
    }
}
