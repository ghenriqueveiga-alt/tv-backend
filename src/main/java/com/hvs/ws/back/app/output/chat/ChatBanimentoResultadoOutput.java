package com.hvs.ws.back.app.output.chat;

import java.util.List;

/** Resultado de banir/desbanir. As mensagens afetadas já vêm com o `aBanido`
 *  atualizado, para o cliente aplicar sem depender apenas do SSE. */
public record ChatBanimentoResultadoOutput(String aUsuarioUuid,
                                           boolean aBanido,
                                           List<ChatMensagemOutput> aMensagens) {
}
