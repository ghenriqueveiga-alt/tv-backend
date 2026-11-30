package com.hvs.ws.back.app.command.chat;

/** O autor da mensagem é resolvido no backend; o cliente envia só o id. */
public record BanirChatUsuarioPorMensagemCommand(Long aMensagemId, String aAdminUuid) {
}
