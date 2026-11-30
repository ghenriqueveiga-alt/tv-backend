package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.RegistrarPropagandaCommand;
import com.hvs.ws.back.app.output.metrica.RegistrarMetricaOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class RegistrarPropagandaUseCase
        extends UseCase<RegistrarPropagandaCommand, Either<Notification, RegistrarMetricaOutput>> {
}
