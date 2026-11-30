package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.RegistrarHeartbeatCommand;
import com.hvs.ws.back.app.output.metrica.RegistrarMetricaOutput;
import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import com.hvs.ws.back.domain.entity.metrica.MetricaHeartbeat;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

import java.util.List;

public class RegistrarHeartbeatUseCaseImpl extends RegistrarHeartbeatUseCase {

    private static final List<String> ESTADOS = List.of(
            MetricaHeartbeat.ESTADO_CONTEUDO,
            MetricaHeartbeat.ESTADO_SLATE,
            MetricaHeartbeat.ESTADO_PROPAGANDA);

    private final MetricaDomainGateway gateway;

    public RegistrarHeartbeatUseCaseImpl(final MetricaDomainGateway aGateway) {

        this.gateway = aGateway;
    }

    @Override
    public Either<Notification, RegistrarMetricaOutput> execute(final RegistrarHeartbeatCommand aIn) {

        if (aIn.aSessaoId() == null || aIn.aSessaoId().isBlank()) {

            return Either.left(Notification.create(new Erro("Sessão de audiência obrigatória.")));
        }

        final String estado = aIn.aEstado() != null ? aIn.aEstado().trim().toLowerCase() : "";

        if (!ESTADOS.contains(estado)) {

            return Either.left(Notification.create(new Erro("Estado de audiência desconhecido: " + aIn.aEstado())));
        }

        // A sessão é o identificador do espectador (uma aba = uma sessão);
        // bloco/programa/página enriquecem o recorte sem serem obrigatórios —
        // o player ainda pode não ter carregado a grade no primeiro batimento.
        this.gateway.registrarHeartbeat(MetricaHeartbeat.de(
                aIn.aSessaoId().trim(),
                aIn.aBlocoId(),
                aIn.aProgramaId(),
                aIn.aPagina(),
                estado));

        return Either.right(RegistrarMetricaOutput.ok());
    }
}
