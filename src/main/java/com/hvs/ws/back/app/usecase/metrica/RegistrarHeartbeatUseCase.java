package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.RegistrarHeartbeatCommand;
import com.hvs.ws.back.app.output.metrica.RegistrarMetricaOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class RegistrarHeartbeatUseCase
        extends UseCase<RegistrarHeartbeatCommand, Either<Notification, RegistrarMetricaOutput>> {
}
