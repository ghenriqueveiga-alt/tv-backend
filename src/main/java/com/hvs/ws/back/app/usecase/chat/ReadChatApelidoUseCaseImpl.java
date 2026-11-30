package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.ReadChatApelidoCommand;
import com.hvs.ws.back.app.output.chat.ChatApelidoOutput;
import com.hvs.ws.back.domain.entity.chat.ChatApelidoGateway;

public class ReadChatApelidoUseCaseImpl extends ReadChatApelidoUseCase {

    private final ChatApelidoGateway gateway;

    public ReadChatApelidoUseCaseImpl(final ChatApelidoGateway gateway) {

        this.gateway = gateway;
    }

    @Override
    public ChatApelidoOutput execute(final ReadChatApelidoCommand aIn) {

        if (aIn == null || aIn.aUsuarioUuid() == null || aIn.aUsuarioUuid().isBlank()) {
            return new ChatApelidoOutput("", false);
        }

        return this.gateway.findByUsuario(aIn.aUsuarioUuid())
                .map(output -> new ChatApelidoOutput(output.aApelido(), true))
                .orElseGet(() -> new ChatApelidoOutput("", false));
    }
}
