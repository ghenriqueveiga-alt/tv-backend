package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.CreateChatMensagemCommand;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class CreateChatMensagemUseCase extends UseCase<CreateChatMensagemCommand, Either<Notification, ChatMensagemOutput>> {
}
