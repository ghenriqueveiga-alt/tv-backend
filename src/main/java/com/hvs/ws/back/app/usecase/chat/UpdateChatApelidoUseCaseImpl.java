package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.UpdateChatApelidoCommand;
import com.hvs.ws.back.app.output.chat.ChatApelidoOutput;
import com.hvs.ws.back.domain.entity.chat.ChatApelido;
import com.hvs.ws.back.domain.entity.chat.ChatApelidoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class UpdateChatApelidoUseCaseImpl extends UpdateChatApelidoUseCase {

    private final ChatApelidoGateway gateway;
    private final ChatBanimentoGateway banimentos;

    public UpdateChatApelidoUseCaseImpl(final ChatApelidoGateway gateway,
                                       final ChatBanimentoGateway banimentos) {

        this.gateway = gateway;
        this.banimentos = banimentos;
    }

    @Override
    @Transactional
    public Either<Notification, ChatApelidoOutput> execute(final UpdateChatApelidoCommand aIn) {

        final String uuid = aIn == null ? null : aIn.aUsuarioUuid();
        final ChatApelido apelido = ChatApelido.from(uuid, aIn == null ? null : aIn.aApelido());
        final var notification = Notification.create();

        if (uuid == null || uuid.isBlank()) {
            notification.append(new Erro("Conta não identificada."));
        } else if (this.banimentos.estaBanido(uuid)) {
            notification.append(new Erro("Sua conta está banida do chat."));
        }
        if (apelido.aApelido().length() > ChatMensagem.APELIDO_MAX) {
            notification.append(new Erro("Nome deve ter no máximo " + ChatMensagem.APELIDO_MAX + " caracteres."));
        }
        if (notification.hasError()) return Either.left(notification);

        // Nome vazio restaura o apelido padrão da conta (claim do token).
        if (apelido.aApelido().isEmpty()) {
            return Try(() -> {
                this.gateway.deleteByUsuario(uuid);
                return new ChatApelidoOutput("", false);
            }).toEither().mapLeft(Notification::create);
        }

        return Try(() -> this.gateway.save(apelido))
                .toEither()
                .bimap(Notification::create, ChatApelidoOutput::from);
    }
}
