package com.hvs.ws.back.app.command.chat;

/** UUID da conta (`sub` do JWT); nunca vem do corpo da requisição. */
public record ReadChatApelidoCommand(String aUsuarioUuid) {
}
