package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.app.output.chat.ReadChatMensagensOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

import java.util.List;

public class ReadChatMensagensUseCaseImpl extends ReadChatMensagensUseCase {

    private final ChatMensagemGateway gateway;
    private final ChatBanimentoGateway banimentos;

    public ReadChatMensagensUseCaseImpl(final ChatMensagemGateway gateway,
                                        final ChatBanimentoGateway banimentos) {

        this.gateway = gateway;
        this.banimentos = banimentos;
    }

    @Override
    public Either<Notification, ReadChatMensagensOutput> execute(final Integer aLimite) {

        final int limite = aLimite == null ? 100 : aLimite;
        final List<ChatMensagemOutput> mensagens = this.gateway.readUltimas(limite).stream()
                .map(mensagem -> ChatMensagemOutput.from(mensagem, this.banimentos))
                .toList();

        return Either.right(new ReadChatMensagensOutput(mensagens));
    }
}
