package com.hvs.ws.back.app.command.chat;

/** Corpo aceito da API: a conta do admin nunca vem do cliente. */
public record BanirChatUsuarioInput(String aUsuarioUuid) {
}
