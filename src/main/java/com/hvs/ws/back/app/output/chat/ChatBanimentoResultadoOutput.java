package com.hvs.ws.back.app.output.chat;

import java.util.List;

/** Resultado de banir/desbanir em uma sala. As mensagens afetadas já vêm com o
 *  `aBanido` atualizado, para o cliente aplicar sem depender apenas do SSE.
 *  `aSala` roteia a atualização sem vazar mensagens de outras linhas. */
public record ChatBanimentoResultadoOutput(String aSala,
                                           String aUsuarioUuid,
                                           boolean aBanido,
                                           List<ChatMensagemOutput> aMensagens) {
}
