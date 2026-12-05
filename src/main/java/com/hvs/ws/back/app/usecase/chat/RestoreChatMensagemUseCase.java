package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.domain.validation.notification.Notification;
import com.hvs.ws.back.app.usecase.UseCase;
import io.vavr.control.Either;

/** Ação de moderação: desfaz a exclusão e recupera o texto original. */
public abstract class RestoreChatMensagemUseCase extends UseCase<Long, Either<Notification, ChatMensagemOutput>> {
}
