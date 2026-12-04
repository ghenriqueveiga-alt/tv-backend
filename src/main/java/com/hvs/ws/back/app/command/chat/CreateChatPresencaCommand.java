package com.hvs.ws.back.app.command.chat;

/**
 * Heartbeat de presença no chat. `aSala` é o id da linha (ou `geral`) e o
 * restante da identidade vem do JWT da conta logada — o cliente nunca escolhe
 * quem está conectado.
 */
public record CreateChatPresencaCommand(String aSala) {
}
