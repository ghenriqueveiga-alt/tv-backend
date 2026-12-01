package com.hvs.ws.back.app.command.chat;

/** `aAdminUuid` vem do JWT; o cliente informa `aUsuarioUuid` e a sala onde
 *  a ação foi feita. O banimento é global, mas as mensagens afetadas e o SSE
 *  ficam limitados à sala. */
public record BanirChatUsuarioCommand(String aUsuarioUuid, String aAdminUuid, String aSala) {
}
