package com.hvs.ws.back.app.command.chat;

/**
 * Leitura do histórico de uma sala de chat. `aSala` é o id da linha vermelha;
 * quando não há linha ativa, o cliente usa `geral`.
 */
public record ReadChatMensagensCommand(Integer aLimite, String aSala) {
}
