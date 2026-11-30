package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.DesbanirChatUsuarioCommand;
import com.hvs.ws.back.app.output.chat.ChatBanimentoResultadoOutput;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class DesbanirChatUsuarioUseCaseImpl extends DesbanirChatUsuarioUseCase {

    private final ChatBanimentoGateway gateway;
    private final ChatMensagemGateway mensagens;

    public DesbanirChatUsuarioUseCaseImpl(final ChatBanimentoGateway gateway,
                                          final ChatMensagemGateway mensagens) {

        this.gateway = gateway;
        this.mensagens = mensagens;
    }

    @Override
    public Either<Notification, ChatBanimentoResultadoOutput> execute(final DesbanirChatUsuarioCommand aIn) {

        final String uuid = aIn == null || aIn.aUsuarioUuid() == null
                ? "" : aIn.aUsuarioUuid().trim();
        if (uuid.isEmpty()) {
            return Either.left(Notification.create(new Erro("Conta inválida.")));
        }

        return desbanir(uuid);
    }

    @Transactional
    private Either<Notification, ChatBanimentoResultadoOutput> desbanir(final String aUuid) {

        return Try(() -> {
            this.gateway.desbanir(aUuid);
            // As mensagens continuam apagadas; só o estado do botão muda.
            final var afetadas = this.mensagens.readPorUsuario(aUuid).stream()
                    .map(mensagem -> ChatMensagemOutput.from(mensagem, this.gateway))
                    .toList();
            return new ChatBanimentoResultadoOutput(aUuid, false, afetadas);
        }).toEither().bimap(Notification::create, resultado -> resultado);
    }
}
