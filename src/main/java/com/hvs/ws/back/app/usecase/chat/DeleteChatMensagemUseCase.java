package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

/** Ação de moderação: substitui o texto da mensagem pela frase padrão. */
public abstract class DeleteChatMensagemUseCase extends UseCase<Long, Either<Notification, ChatMensagemOutput>> {
}
