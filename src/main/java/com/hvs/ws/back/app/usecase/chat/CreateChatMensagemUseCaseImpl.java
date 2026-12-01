package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.CreateChatMensagemCommand;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class CreateChatMensagemUseCaseImpl extends CreateChatMensagemUseCase {

    private final ChatMensagemGateway gateway;
    private final ChatBanimentoGateway banimentos;

    public CreateChatMensagemUseCaseImpl(final ChatMensagemGateway gateway,
                                         final ChatBanimentoGateway banimentos) {

        this.gateway = gateway;
        this.banimentos = banimentos;
    }

    @Override
    public Either<Notification, ChatMensagemOutput> execute(final CreateChatMensagemCommand aIn) {

        final var notification = Notification.create();

        // Banimento é checado no servidor: bloquear só o botão do frontend não
        // impediria uma chamada direta à API com o token da conta banida.
        if (aIn != null && this.banimentos.estaBanido(aIn.aUsuarioUuid())) {
            notification.append(new Erro("Sua conta está banida do chat."));
            return Either.left(notification);
        }

        // Uma linha só: quebras e espaços repetidos viram um espaço.
        final String apelido = aIn.aApelido() == null ? "" : aIn.aApelido().trim().replaceAll("\\s+", " ");
        final String texto = aIn.aTexto() == null ? "" : aIn.aTexto().trim().replaceAll("\\s+", " ");

        if (apelido.isEmpty() || apelido.length() > ChatMensagem.APELIDO_MAX) {
            notification.append(new Erro("Apelido deve ter entre 1 e " + ChatMensagem.APELIDO_MAX + " caracteres."));
        }
        if (texto.isEmpty() || texto.length() > ChatMensagem.TEXTO_MAX) {
            notification.append(new Erro("Mensagem deve ter entre 1 e " + ChatMensagem.TEXTO_MAX + " caracteres."));
        }
        if (notification.hasError()) return Either.left(notification);

        return salvar(ChatMensagem.create(aIn.aSala(), apelido, texto,
                aIn.aUsuarioUuid(), aIn.aAutorAdmin()));
    }

    @Transactional
    private Either<Notification, ChatMensagemOutput> salvar(final ChatMensagem aMensagem) {

        return Try(() -> this.gateway.create(aMensagem))
                .toEither()
                .bimap(Notification::create, salva -> ChatMensagemOutput.from(salva, this.banimentos));
    }
}
