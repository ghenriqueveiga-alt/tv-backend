package com.hvs.ws.back.app.output.chat;

/** Confirma a limpeza total e diz quando ela aconteceu (epoch millis).
 *  O mesmo valor vai na resposta HTTP e no evento SSE, para os clientes
 *  descartarem mensagens antigas que ainda estavam em voo. */
public record ChatLimpezaOutput(long aLimpoEm) {
}
