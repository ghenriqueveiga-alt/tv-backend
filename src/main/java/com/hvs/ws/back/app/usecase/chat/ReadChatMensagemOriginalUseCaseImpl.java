package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatMensagemOriginalOutput;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public class ReadChatMensagemOriginalUseCaseImpl extends ReadChatMensagemOriginalUseCase {

    private final ChatMensagemGateway gateway;

    public ReadChatMensagemOriginalUseCaseImpl(final ChatMensagemGateway gateway) {

        this.gateway = gateway;
    }

    @Override
    public Either<Notification, ChatMensagemOriginalOutput> execute(final Long aId) {

        if (aId == null || aId <= 0) {
            return Either.left(Notification.create(new Erro("Mensagem inválida.")));
        }

        final var encontrada = this.gateway.findById(aId);
        if (encontrada.isEmpty()) {
            return Either.left(Notification.create(new Erro("Mensagem não encontrada.")));
        }

        final var mensagem = encontrada.get();
        if (!mensagem.aApagada()) {
            return Either.left(Notification.create(
                    new Erro("Esta mensagem não está apagada.")));
        }
        if (mensagem.aTextoOriginal() == null || mensagem.aTextoOriginal().isBlank()) {
            return Either.left(Notification.create(
                    new Erro("O texto original desta mensagem não está disponível.")));
        }

        return Either.right(ChatMensagemOriginalOutput.from(mensagem));
    }
}
