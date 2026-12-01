package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.ReadChatMensagensCommand;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.app.output.chat.ReadChatMensagensOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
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
    public Either<Notification, ReadChatMensagensOutput> execute(final ReadChatMensagensCommand aIn) {

        final int limite = aIn == null || aIn.aLimite() == null ? 100 : aIn.aLimite();
        final String sala = aIn == null ? ChatMensagem.SALA_GERAL : aIn.aSala();
        final List<ChatMensagemOutput> mensagens = this.gateway.readUltimas(limite, sala).stream()
                .map(mensagem -> ChatMensagemOutput.from(mensagem, this.banimentos))
                .toList();

        return Either.right(new ReadChatMensagensOutput(mensagens));
    }
}
