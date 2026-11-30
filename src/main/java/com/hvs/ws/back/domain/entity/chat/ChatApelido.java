package com.hvs.ws.back.domain.entity.chat;

/** Apelido escolhido pelo usuário para o chat, identificado pelo `sub` do JWT. */
public record ChatApelido(String aUsuarioUuid, String aApelido) {

    public static ChatApelido from(final String aUsuarioUuid, final String aApelido) {

        final String apelido = aApelido == null
                ? ""
                : aApelido.trim().replaceAll("\\s+", " ");

        return new ChatApelido(aUsuarioUuid, apelido);
    }
}
