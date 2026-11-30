package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.ReadChatBanimentoStatusCommand;
import com.hvs.ws.back.app.output.chat.ChatStatusOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public class ReadChatBanimentoStatusUseCaseImpl extends ReadChatBanimentoStatusUseCase {

    private final ChatBanimentoGateway gateway;

    public ReadChatBanimentoStatusUseCaseImpl(final ChatBanimentoGateway gateway) {

        this.gateway = gateway;
    }

    @Override
    public Either<Notification, ChatStatusOutput> execute(final ReadChatBanimentoStatusCommand aIn) {

        final String uuid = aIn == null || aIn.aUsuarioUuid() == null
                ? "" : aIn.aUsuarioUuid().trim();
        if (uuid.isEmpty()) {
            return Either.left(Notification.create(new Erro("Conta não identificada.")));
        }

        return Either.right(new ChatStatusOutput(this.gateway.estaBanido(uuid)));
    }
}
