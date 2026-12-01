package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.DesbanirChatUsuarioPorMensagemCommand;
import com.hvs.ws.back.app.output.chat.ChatBanimentoResultadoOutput;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class DesbanirChatUsuarioPorMensagemUseCaseImpl extends DesbanirChatUsuarioPorMensagemUseCase {

    private final ChatMensagemGateway mensagens;
    private final ChatBanimentoGateway banimentos;

    public DesbanirChatUsuarioPorMensagemUseCaseImpl(final ChatMensagemGateway mensagens,
                                                     final ChatBanimentoGateway banimentos) {

        this.mensagens = mensagens;
        this.banimentos = banimentos;
    }

    @Override
    public Either<Notification, ChatBanimentoResultadoOutput> execute(final DesbanirChatUsuarioPorMensagemCommand aIn) {

        final Long id = aIn == null ? null : aIn.aMensagemId();
        if (id == null || id <= 0) {
            return Either.left(Notification.create(new Erro("Mensagem inválida.")));
        }

        return this.mensagens.findById(id)
                .map(this::desbanir)
                .orElseGet(() -> Either.left(Notification.create(new Erro("Mensagem não encontrada."))));
    }

    @Transactional
    private Either<Notification, ChatBanimentoResultadoOutput> desbanir(final ChatMensagem aMensagem) {

        final String uuid = aMensagem.aUsuarioUuid();
        final String sala = aMensagem.aSala();
        if (uuid == null || uuid.isBlank()) {
            return Either.left(Notification.create(
                    new Erro("Mensagem antiga sem autor identificado. Use o painel Banidos.")));
        }

        return Try(() -> {
            this.banimentos.desbanir(uuid);
            final var afetadas = this.mensagens.readPorUsuario(uuid, sala).stream()
                    .map(mensagem -> ChatMensagemOutput.from(mensagem, this.banimentos))
                    .toList();
            return new ChatBanimentoResultadoOutput(sala, uuid, false, afetadas);
        }).toEither().bimap(Notification::create, resultado -> resultado);
    }
}
