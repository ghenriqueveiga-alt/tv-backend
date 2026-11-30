package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.ReadUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.ReadUsuarioOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadUsuarioUseCase extends UseCase<ReadUsuarioCommand, Either<Notification, ReadUsuarioOutput>> {
}
