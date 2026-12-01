package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.BanirChatUsuarioPorMensagemCommand;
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

/** Banimento a partir de uma mensagem: o autor e a sala vêm do backend. */
public class BanirChatUsuarioPorMensagemUseCaseImpl extends BanirChatUsuarioPorMensagemUseCase {

    private final ChatMensagemGateway mensagens;
    private final ChatBanimentoGateway banimentos;

    public BanirChatUsuarioPorMensagemUseCaseImpl(final ChatMensagemGateway mensagens,
                                                  final ChatBanimentoGateway banimentos) {

        this.mensagens = mensagens;
        this.banimentos = banimentos;
    }

    @Override
    public Either<Notification, ChatBanimentoResultadoOutput> execute(final BanirChatUsuarioPorMensagemCommand aIn) {

        final Long id = aIn == null ? null : aIn.aMensagemId();
        if (id == null || id <= 0) {
            return Either.left(Notification.create(new Erro("Mensagem inválida.")));
        }

        return this.mensagens.findById(id)
                .map(mensagem -> banir(mensagem, aIn.aAdminUuid()))
                .orElseGet(() -> Either.left(Notification.create(new Erro("Mensagem não encontrada."))));
    }

    @Transactional
    private Either<Notification, ChatBanimentoResultadoOutput> banir(final ChatMensagem aMensagem,
                                                                     final String aAdminUuid) {

        final String uuid = aMensagem.aUsuarioUuid();
        final String sala = aMensagem.aSala();
        if (uuid == null || uuid.isBlank()) {
            return Either.left(Notification.create(
                    new Erro("Mensagem antiga sem autor identificado. Use o painel Banidos.")));
        }
        if (aAdminUuid != null && aAdminUuid.equals(uuid)) {
            return Either.left(Notification.create(new Erro("Você não pode banir sua própria conta.")));
        }

        return Try(() -> {
            this.banimentos.banir(uuid);
            final var afetadas = this.mensagens.apagarPorUsuario(uuid, sala).stream()
                    .map(mensagem -> ChatMensagemOutput.from(mensagem, this.banimentos))
                    .toList();
            return new ChatBanimentoResultadoOutput(sala, uuid, true, afetadas);
        }).toEither().bimap(Notification::create, resultado -> resultado);
    }
}
