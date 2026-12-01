package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.BanirChatUsuarioCommand;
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

public class BanirChatUsuarioUseCaseImpl extends BanirChatUsuarioUseCase {

    private final ChatBanimentoGateway gateway;
    private final ChatMensagemGateway mensagens;

    public BanirChatUsuarioUseCaseImpl(final ChatBanimentoGateway gateway,
                                       final ChatMensagemGateway mensagens) {

        this.gateway = gateway;
        this.mensagens = mensagens;
    }

    @Override
    public Either<Notification, ChatBanimentoResultadoOutput> execute(final BanirChatUsuarioCommand aIn) {

        final String uuid = aIn == null || aIn.aUsuarioUuid() == null
                ? "" : aIn.aUsuarioUuid().trim();
        final String admin = aIn == null || aIn.aAdminUuid() == null
                ? "" : aIn.aAdminUuid().trim();
        final String sala = aIn == null ? ChatMensagem.SALA_GERAL : ChatMensagem.normalizarSala(aIn.aSala());
        final var notification = Notification.create();

        if (uuid.isEmpty()) {
            notification.append(new Erro("Conta inválida."));
        }
        if (!admin.isEmpty() && admin.equals(uuid)) {
            notification.append(new Erro("Você não pode banir sua própria conta."));
        }
        if (notification.hasError()) return Either.left(notification);

        return banir(uuid, sala);
    }

    @Transactional
    private Either<Notification, ChatBanimentoResultadoOutput> banir(final String aUuid, final String aSala) {

        return Try(() -> {
            this.gateway.banir(aUuid);
            // O banimento é global, mas só as mensagens desta sala são marcadas
            // e publicadas — as outras linhas continuam com seu histórico.
            final var afetadas = this.mensagens.apagarPorUsuario(aUuid, aSala).stream()
                    .map(mensagem -> ChatMensagemOutput.from(mensagem, this.gateway))
                    .toList();
            return new ChatBanimentoResultadoOutput(aSala, aUuid, true, afetadas);
        }).toEither().bimap(Notification::create, resultado -> resultado);
    }
}
