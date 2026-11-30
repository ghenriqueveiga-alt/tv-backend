package com.hvs.ws.back.app.command.chat;

/**
 * `aUsuarioUuid` é preenchido pelo controller com o `sub` do JWT. O cliente
 * envia apenas `aApelido`.
 */
public record UpdateChatApelidoCommand(String aUsuarioUuid, String aApelido) {
}
