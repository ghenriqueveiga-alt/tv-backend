package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.RegistrarPropagandaCommand;
import com.hvs.ws.back.app.output.metrica.RegistrarMetricaOutput;
import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import com.hvs.ws.back.domain.entity.metrica.MetricaPropagandaEvento;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public class RegistrarPropagandaUseCaseImpl extends RegistrarPropagandaUseCase {

    private final MetricaDomainGateway gateway;

    public RegistrarPropagandaUseCaseImpl(final MetricaDomainGateway aGateway) {

        this.gateway = aGateway;
    }

    @Override
    public Either<Notification, RegistrarMetricaOutput> execute(final RegistrarPropagandaCommand aIn) {

        if (aIn.aSessaoId() == null || aIn.aSessaoId().isBlank()) {

            return Either.left(Notification.create(new Erro("Sessão de audiência obrigatória.")));
        }

        if (aIn.aPropagandaId() == null) {

            return Either.left(Notification.create(new Erro("Propaganda obrigatória.")));
        }

        final String evento = aIn.aEvento() != null ? aIn.aEvento().trim().toLowerCase() : "";

        if (!MetricaPropagandaEvento.EVENTOS.contains(evento)) {

            return Either.left(Notification.create(new Erro("Evento de propaganda desconhecido: " + aIn.aEvento())));
        }

        this.gateway.registrarPropagandaEvento(MetricaPropagandaEvento.de(
                aIn.aSessaoId().trim(),
                aIn.aPropagandaId(),
                aIn.aBlocoId(),
                evento));

        return Either.right(RegistrarMetricaOutput.ok());
    }
}
