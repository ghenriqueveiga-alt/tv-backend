package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.ReadAllUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.ReadAllUsuarioOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadAllUsuarioUseCase extends UseCase<ReadAllUsuarioCommand, Either<Notification, ReadAllUsuarioOutput>> {
}
