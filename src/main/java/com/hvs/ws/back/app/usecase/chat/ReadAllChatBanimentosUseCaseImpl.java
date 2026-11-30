package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatBanimentoListaOutput;
import com.hvs.ws.back.app.output.chat.ChatBanimentoOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import com.hvs.ws.back.domain.entity.usuario.UsuarioUuid;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ReadAllChatBanimentosUseCaseImpl extends ReadAllChatBanimentosUseCase {

    private final ChatBanimentoGateway gateway;
    private final UsuarioDomainGateway usuarios;

    public ReadAllChatBanimentosUseCaseImpl(final ChatBanimentoGateway gateway,
                                            final UsuarioDomainGateway usuarios) {

        this.gateway = gateway;
        this.usuarios = usuarios;
    }

    @Override
    public Either<Notification, ChatBanimentoListaOutput> execute(final Void aIn) {

        final List<ChatBanimentoOutput> contas = new ArrayList<>();
        for (final var banimento : this.gateway.listar()) {

            String nome = banimento.aUsuarioUuid();
            String login = "";
            try {
                final var conta = this.usuarios.readByUuid(UsuarioUuid.from(banimento.aUsuarioUuid()));
                if (conta.isPresent()) {
                    final String nomeConta = conta.get().getNome();
                    nome = nomeConta != null && !nomeConta.isBlank()
                            ? nomeConta : conta.get().getLogin();
                    login = conta.get().getLogin() == null ? "" : conta.get().getLogin();
                }
            } catch (final Exception ignorado) {
                // Conta removida do Keycloak: o uuid ainda identifica o banimento.
            }

            contas.add(new ChatBanimentoOutput(
                    banimento.aUsuarioUuid(),
                    nome,
                    login,
                    banimento.aCriadoEm().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()));
        }

        return Either.right(new ChatBanimentoListaOutput(contas));
    }
}
