package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.ReadAudienciaCommand;
import com.hvs.ws.back.app.output.metrica.AudienciaOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadAudienciaUseCase
        extends UseCase<ReadAudienciaCommand, Either<Notification, AudienciaOutput>> {
}
