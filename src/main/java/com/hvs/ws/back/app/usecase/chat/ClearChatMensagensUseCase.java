package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.output.chat.ChatLimpezaOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

/** Ação de moderação: remove todas as mensagens da sala informada (nome da sala). */
public abstract class ClearChatMensagensUseCase extends UseCase<String, Either<Notification, ChatLimpezaOutput>> {
}
