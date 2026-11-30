package com.hvs.ws.back.app.command.usuario;

public record CreateUsuarioCommand(String login,
                                   String senha,
                                   String nome,
                                   String role) {

    public static CreateUsuarioCommand from(final CreateUsuarioCommand aInput) {

        return new CreateUsuarioCommand(
                aInput.login,
                aInput.senha,
                aInput.nome,
                aInput.role);
    }
}
