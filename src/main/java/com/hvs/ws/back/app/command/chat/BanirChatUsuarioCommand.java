package com.hvs.ws.back.app.command.chat;

/** `aAdminUuid` vem do JWT; o cliente só informa `aUsuarioUuid`. */
public record BanirChatUsuarioCommand(String aUsuarioUuid, String aAdminUuid) {
}
