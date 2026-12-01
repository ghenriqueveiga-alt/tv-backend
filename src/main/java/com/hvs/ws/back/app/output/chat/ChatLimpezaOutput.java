package com.hvs.ws.back.app.output.chat;

/** Confirma a limpeza de UMA sala e diz quando ela aconteceu (epoch millis).
 *  O mesmo valor vai na resposta HTTP e no evento SSE, para os clientes
 *  descartarem mensagens antigas que ainda estavam em voo. `aSala` evita que
 *  limpar o chat de uma linha esvazie o chat das outras. */
public record ChatLimpezaOutput(String aSala, long aLimpoEm) {
}
