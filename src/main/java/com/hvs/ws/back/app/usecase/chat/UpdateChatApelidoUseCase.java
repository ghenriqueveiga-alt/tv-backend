package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.UpdateChatApelidoCommand;
import com.hvs.ws.back.app.output.chat.ChatApelidoOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class UpdateChatApelidoUseCase extends UseCase<UpdateChatApelidoCommand, Either<Notification, ChatApelidoOutput>> {
}
