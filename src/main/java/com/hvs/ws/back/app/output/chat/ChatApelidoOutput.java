package com.hvs.ws.back.app.output.chat;

import com.hvs.ws.back.domain.entity.chat.ChatApelido;

public record ChatApelidoOutput(String aApelido, boolean aPersonalizado) {

    public static ChatApelidoOutput from(final ChatApelido aApelido) {

        return new ChatApelidoOutput(aApelido.aApelido(), true);
    }
}
