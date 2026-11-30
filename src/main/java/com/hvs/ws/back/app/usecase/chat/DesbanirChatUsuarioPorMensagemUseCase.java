package com.hvs.ws.back.app.usecase.chat;

import com.hvs.ws.back.app.command.chat.DesbanirChatUsuarioPorMensagemCommand;
import com.hvs.ws.back.app.output.chat.ChatBanimentoResultadoOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class DesbanirChatUsuarioPorMensagemUseCase extends UseCase<DesbanirChatUsuarioPorMensagemCommand, Either<Notification, ChatBanimentoResultadoOutput>> {
}
