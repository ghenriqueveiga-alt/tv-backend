package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.ReadChatMensagensCommand;
import com.hvs.ws.back.app.output.chat.ReadChatMensagensOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadChatMensagensUseCase extends UseCase<ReadChatMensagensCommand, Either<Notification, ReadChatMensagensOutput>> {
}
