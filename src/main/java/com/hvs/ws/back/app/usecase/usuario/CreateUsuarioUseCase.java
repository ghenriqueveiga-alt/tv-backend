package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.CreateUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.CreateUsuarioOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class CreateUsuarioUseCase extends UseCase<CreateUsuarioCommand, Either<Notification, CreateUsuarioOutput>> {
}
