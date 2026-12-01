package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatLimpezaOutput;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class ClearChatMensagensUseCaseImpl extends ClearChatMensagensUseCase {

    private final ChatMensagemGateway gateway;

    public ClearChatMensagensUseCaseImpl(final ChatMensagemGateway gateway) {

        this.gateway = gateway;
    }

    @Override
    @Transactional
    public Either<Notification, ChatLimpezaOutput> execute(final String aSala) {

        final String sala = ChatMensagem.normalizarSala(aSala);

        return Try(() -> {
                    this.gateway.limpar(sala);
                    // Marca o instante DEPOIS da exclusão: mensagens antigas
                    // que ainda chegam ao cliente ficam abaixo deste limite.
                    return new ChatLimpezaOutput(sala, System.currentTimeMillis());
                })
                .toEither()
                .bimap(Notification::create, limpeza -> limpeza);
    }
}
