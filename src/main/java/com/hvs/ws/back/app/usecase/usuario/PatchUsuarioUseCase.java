package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.PatchUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.PatchUsuarioOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class PatchUsuarioUseCase extends UseCase<PatchUsuarioCommand, Either<Notification, PatchUsuarioOutput>> {
}
