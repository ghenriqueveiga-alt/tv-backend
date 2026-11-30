package com.hvs.ws.back.app.usecase.metrica;

import com.hvs.ws.back.app.command.metrica.ReadAudienciaCommand;
import com.hvs.ws.back.app.output.metrica.AudienciaOutput;
import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

import java.time.LocalDateTime;

public class ReadAudienciaUseCaseImpl extends ReadAudienciaUseCase {

    /** Janela do "agora": três batimentos perdidos (30 s cada) tiram o
     *  espectador da contagem. */
    private static final long JANELA_AGORA_SEGUNDOS = 90;

    private static final int MINUTOS_MIN = 5;
    private static final int MINUTOS_MAX = 1440; // 24 h de série

    private final MetricaDomainGateway gateway;

    public ReadAudienciaUseCaseImpl(final MetricaDomainGateway aGateway) {

        this.gateway = aGateway;
    }

    @Override
    public Either<Notification, AudienciaOutput> execute(final ReadAudienciaCommand aIn) {

        final int minutos = aIn.aMinutos() != null
                ? Math.min(Math.max(aIn.aMinutos(), MINUTOS_MIN), MINUTOS_MAX)
                : 60;

        final var agora = LocalDateTime.now();
        final var janelaAgora = agora.minusSeconds(JANELA_AGORA_SEGUNDOS);

        return Either.right(AudienciaOutput.from(
                this.gateway.espectadoresDesde(janelaAgora),
                this.gateway.espectadoresPorEstado(janelaAgora),
                this.gateway.espectadoresPorBloco(janelaAgora),
                this.gateway.serieEspectadores(agora.minusMinutes(minutos))));
    }
}
