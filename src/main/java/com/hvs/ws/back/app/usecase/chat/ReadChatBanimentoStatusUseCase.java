package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.ReadChatBanimentoStatusCommand;
import com.hvs.ws.back.app.output.chat.ChatStatusOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadChatBanimentoStatusUseCase extends UseCase<ReadChatBanimentoStatusCommand, Either<Notification, ChatStatusOutput>> {
}
