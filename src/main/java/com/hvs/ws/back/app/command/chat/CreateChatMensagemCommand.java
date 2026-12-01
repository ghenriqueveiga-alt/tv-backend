package com.hvs.ws.back.app.command.chat;

/**
 * `aApelido`, `aUsuarioUuid` e `aAutorAdmin` são preenchidos pelo controller
 * com os dados do JWT da conta logada; valores enviados pelo cliente são
 * ignorados. `aSala` é o id da linha e separa o chat de cada linha.
 * `aAutorAdmin` permite esconder o botão de banimento nas próprias
 * mensagens do admin, sem precisar publicar o uuid no SSE público.
 */
public record CreateChatMensagemCommand(String aSala,
                                        String aApelido,
                                        String aTexto,
                                        String aUsuarioUuid,
                                        boolean aAutorAdmin) {
}
