package com.hvs.ws.back.domain.entity.chat;

import java.time.LocalDateTime;

/**
 * Mensagem do chat ao vivo. Cada linha vermelha tem sua própria sala, então
 * `aSala` separa o histórico e o SSE de uma linha dos das outras. A sala
 * `geral` é usada pelo ao-vivo sem linha escolhida.
 * Domínio simples: apelido curto, texto de uma linha e instante do envio. O
 * histórico fica no banco; o SSE só entrega o que é novo.
 * `aApagada` marca a mensagem moderada: o texto original é substituído pela
 * frase padrão, mas o registro permanece no histórico.
 * `aTextoOriginal` guarda o texto anterior à moderação, permitindo desfazer a
 * exclusão. Fica null nas mensagens apagadas antes desta coluna existir; essas
 * não têm como recuperar o conteúdo.
 * `aUsuarioUuid` é o `sub` do JWT do autor; mensagens antigas podem não tê-lo.
 * `aAutorAdmin` identifica mensagens de admin para o cliente esconder o botão
 * de banimento (contas admin não podem ser banidas do chat).
 */
public record ChatMensagem(Long aId,
                           String aSala,
                           String aApelido,
                           String aTexto,
                           LocalDateTime aCriadoEm,
                           boolean aApagada,
                           String aUsuarioUuid,
                           boolean aAutorAdmin,
                           String aTextoOriginal) {

    public static final String SALA_GERAL = "geral";
    public static final int APELIDO_MAX = 24;
    public static final int TEXTO_MAX = 300;
    public static final int SALA_MAX = 100;
    public static final String TEXTO_APAGADO = "essa mensagem foi apagada por um moderador";

    public static ChatMensagem create(final String aSala,
                                      final String aApelido,
                                      final String aTexto,
                                      final String aUsuarioUuid,
                                      final boolean aAutorAdmin) {

        return new ChatMensagem(null, normalizarSala(aSala), aApelido, aTexto,
                LocalDateTime.now(), false, aUsuarioUuid, aAutorAdmin, null);
    }

    /** Sala sempre curta e sem caracteres de query/URL. */
    public static String normalizarSala(final String aSala) {

        if (aSala == null || aSala.isBlank()) return SALA_GERAL;
        final String sala = aSala.trim().replaceAll("[^A-Za-z0-9_-]", "_");
        return sala.isEmpty() ? SALA_GERAL : sala.substring(0, Math.min(sala.length(), SALA_MAX));
    }

    /** Substitui o texto pela frase de moderação (idempotente) e preserva o
     *  texto anterior em `aTextoOriginal`. Mensagens de administradores não
     *  podem ser apagadas individualmente; a limpeza da sala remove todas,
     *  inclusive as delas. */
    public ChatMensagem apagar() {

        if (this.aApagada || this.aAutorAdmin) return this;
        return new ChatMensagem(this.aId, this.aSala, this.aApelido, TEXTO_APAGADO,
                this.aCriadoEm, true, this.aUsuarioUuid, this.aAutorAdmin, this.aTexto);
    }

    /** Desfaz a exclusão de moderação, voltando ao texto original. Devolve a
     *  própria mensagem quando ela não está apagada ou quando o original não
     *  foi registrado (mensagens apagadas antes da coluna existir). */
    public ChatMensagem restaurar() {

        if (!this.aApagada) return this;
        if (this.aTextoOriginal == null || this.aTextoOriginal.isBlank()) return this;

        return new ChatMensagem(this.aId, this.aSala, this.aApelido, this.aTextoOriginal,
                this.aCriadoEm, false, this.aUsuarioUuid, this.aAutorAdmin, this.aTextoOriginal);
    }
}
