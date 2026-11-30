package com.hvs.ws.back.app.command.chat;

/**
 * `aApelido`, `aUsuarioUuid` e `aAutorAdmin` são preenchidos pelo controller
 * com os dados do JWT da conta logada; valores enviados pelo cliente são
 * ignorados. `aAutorAdmin` permite esconder o botão de banimento nas próprias
 * mensagens do admin, sem precisar publicar o uuid no SSE público.
 */
public record CreateChatMensagemCommand(String aApelido,
                                        String aTexto,
                                        String aUsuarioUuid,
                                        boolean aAutorAdmin) {
}
