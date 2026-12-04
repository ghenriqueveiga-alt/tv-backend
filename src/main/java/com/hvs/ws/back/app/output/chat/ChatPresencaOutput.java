package com.hvs.ws.back.app.output.chat;

/** Conta conectada a uma sala do chat. O uuid permite ao admin banir
 *  diretamente pela lista de conectados. */
public record ChatPresencaOutput(String aUsuarioUuid,
                                 String aApelido,
                                 boolean aAdmin,
                                 long aVistoEm) {
}
