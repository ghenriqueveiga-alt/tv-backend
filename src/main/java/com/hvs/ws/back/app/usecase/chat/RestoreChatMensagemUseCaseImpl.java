package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class RestoreChatMensagemUseCaseImpl extends RestoreChatMensagemUseCase {

    private final ChatMensagemGateway gateway;
    private final ChatBanimentoGateway banimentos;

    public RestoreChatMensagemUseCaseImpl(final ChatMensagemGateway gateway,
                                          final ChatBanimentoGateway banimentos) {

        this.gateway = gateway;
        this.banimentos = banimentos;
    }

    @Override
    public Either<Notification, ChatMensagemOutput> execute(final Long aId) {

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

        return salvar(mensagem.restaurar());
    }

    @Transactional
    private Either<Notification, ChatMensagemOutput> salvar(final ChatMensagem aMensagem) {

        return Try(() -> this.gateway.atualizar(aMensagem))
                .toEither()
                .bimap(Notification::create, salva -> ChatMensagemOutput.from(salva, this.banimentos));
    }
}
