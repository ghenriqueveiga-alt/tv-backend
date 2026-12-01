package com.hvs.ws.back.app.output.chat;

import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;

import java.time.ZoneId;

/**
 * Mensagem pronta para o cliente. `aSala` identifica o chat da linha e também
 * é usada para rotear o SSE apenas aos espectadores daquela sala.
 * `aCriadoEm` é epoch millis, sem ambiguidade de fuso entre o servidor e o
 * navegador. `aBanido` é null quando a mensagem é antiga e não registra o
 * autor; assim o admin não recebe um botão que não funciona, sem expor o uuid
 * no SSE público. `aAutorAdmin` marca mensagens de admin, que nunca têm botão
 * de banimento.
 */
public record ChatMensagemOutput(Long aId,
                                 String aSala,
                                 String aApelido,
                                 String aTexto,
                                 long aCriadoEm,
                                 boolean aApagada,
                                 Boolean aBanido,
                                 boolean aAutorAdmin) {

    public static ChatMensagemOutput from(final ChatMensagem aMensagem,
                                          final ChatBanimentoGateway aBanimentos) {

        final String uuid = aMensagem.aUsuarioUuid();
        final Boolean banido = uuid == null || uuid.isBlank()
                ? null
                : aBanimentos.estaBanido(uuid);

        return new ChatMensagemOutput(
                aMensagem.aId(),
                aMensagem.aSala(),
                aMensagem.aApelido(),
                aMensagem.aTexto(),
                aMensagem.aCriadoEm().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                aMensagem.aApagada(),
                banido,
                aMensagem.aAutorAdmin());
    }
}
