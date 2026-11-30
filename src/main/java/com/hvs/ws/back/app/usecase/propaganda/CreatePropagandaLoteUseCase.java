package com.hvs.ws.back.app.usecase.propaganda;

import com.hvs.ws.back.app.command.propaganda.CreatePropagandaLoteCommand;
import com.hvs.ws.back.app.output.propaganda.CreatePropagandaLoteOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class CreatePropagandaLoteUseCase extends UseCase<CreatePropagandaLoteCommand, Either<Notification, CreatePropagandaLoteOutput>> {
}
