package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatMensagemOriginalOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

/** Leitura do texto original de uma mensagem apagada; exclusiva do admin. */
public abstract class ReadChatMensagemOriginalUseCase
        extends UseCase<Long, Either<Notification, ChatMensagemOriginalOutput>> {
}
