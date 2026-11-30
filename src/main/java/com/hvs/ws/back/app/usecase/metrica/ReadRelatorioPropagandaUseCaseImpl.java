package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.ReadRelatorioPropagandaCommand;
import com.hvs.ws.back.app.output.metrica.RelatorioPropagandaOutput;
import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

import java.time.LocalDateTime;

public class ReadRelatorioPropagandaUseCaseImpl extends ReadRelatorioPropagandaUseCase {

    private static final int DIAS_MIN = 1;
    private static final int DIAS_MAX = 365;

    private final MetricaDomainGateway gateway;

    public ReadRelatorioPropagandaUseCaseImpl(final MetricaDomainGateway aGateway) {

        this.gateway = aGateway;
    }

    @Override
    public Either<Notification, RelatorioPropagandaOutput> execute(final ReadRelatorioPropagandaCommand aIn) {

        final int dias = aIn.aDias() != null
                ? Math.min(Math.max(aIn.aDias(), DIAS_MIN), DIAS_MAX)
                : 30;

        return Either.right(RelatorioPropagandaOutput.from(
                this.gateway.relatorioPropaganda(LocalDateTime.now().minusDays(dias))));
    }
}
