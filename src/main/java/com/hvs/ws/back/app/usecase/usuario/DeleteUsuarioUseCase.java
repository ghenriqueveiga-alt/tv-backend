package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.DeleteUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.DeleteUsuarioOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class DeleteUsuarioUseCase extends UseCase<DeleteUsuarioCommand, Either<Notification, DeleteUsuarioOutput>> {
}
