package com.hvs.ws.back.domain.entity.chat;

import java.time.LocalDateTime;

/**
 * Mensagem do chat ao vivo. Domínio simples: apelido curto, texto de uma linha
 * e instante do envio. O histórico fica no banco; o SSE só entrega o que é novo.
 * `aApagada` marca a mensagem moderada: o texto original é substituído pela
 * frase padrão, mas o registro permanece no histórico.
 * `aUsuarioUuid` é o `sub` do JWT do autor; mensagens antigas podem não tê-lo.
 * `aAutorAdmin` identifica mensagens de admin para o cliente esconder o botão
 * de banimento (contas admin não podem ser banidas do chat).
 */
public record ChatMensagem(Long aId,
                           String aApelido,
                           String aTexto,
                           LocalDateTime aCriadoEm,
                           boolean aApagada,
                           String aUsuarioUuid,
                           boolean aAutorAdmin) {

    public static final int APELIDO_MAX = 24;
    public static final int TEXTO_MAX = 300;
    public static final String TEXTO_APAGADO = "essa mensagem foi apagada por um moderador";

    public static ChatMensagem create(final String aApelido,
                                      final String aTexto,
                                      final String aUsuarioUuid,
                                      final boolean aAutorAdmin) {

        return new ChatMensagem(null, aApelido, aTexto, LocalDateTime.now(),
                false, aUsuarioUuid, aAutorAdmin);
    }

    /** Substitui o texto pela frase de moderação (idempotente). */
    public ChatMensagem apagar() {

        if (this.aApagada) return this;
        return new ChatMensagem(this.aId, this.aApelido, TEXTO_APAGADO,
                this.aCriadoEm, true, this.aUsuarioUuid, this.aAutorAdmin);
    }
}
