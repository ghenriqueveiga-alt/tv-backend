package com.hvs.ws.back.app.output.chat;

/** Mantido para compatibilidade de clientes antigos que só liam status/uuid. */
public record ChatBanimentoAcaoOutput(String aUsuarioUuid, boolean aBanido) {
}
