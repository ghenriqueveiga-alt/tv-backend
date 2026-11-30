package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.ReadRelatorioPropagandaCommand;
import com.hvs.ws.back.app.output.metrica.RelatorioPropagandaOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadRelatorioPropagandaUseCase
        extends UseCase<ReadRelatorioPropagandaCommand, Either<Notification, RelatorioPropagandaOutput>> {
}
