package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.UpdateUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.UpdateUsuarioOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class UpdateUsuarioUseCase extends UseCase<UpdateUsuarioCommand, Either<Notification, UpdateUsuarioOutput>> {
}
