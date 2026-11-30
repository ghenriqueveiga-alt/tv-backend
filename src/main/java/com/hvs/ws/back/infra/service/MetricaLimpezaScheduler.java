package com.hvs.ws.back.infra.service;

import com.hvs.ws.back.domain.entity.metrica.MetricaDomainGateway;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Retenção das métricas: o batimento cresce ~2880 linhas por espectador por
 * dia, então ele só precisa ficar (o painel olha no máximo 24 h). Os eventos
 * de propaganda são poucos e valem guarda por mais tempo.
 */
@Component
public class MetricaLimpezaScheduler {

    private static final int DIAS_HEARTBEAT = 7;
    private static final int DIAS_PROPAGANDA = 180;

    private final MetricaDomainGateway gateway;

    public MetricaLimpezaScheduler(final MetricaDomainGateway aGateway) {

        this.gateway = aGateway;
    }

    /** Todo dia, de madrugada (fora do pico de audiência). */
    @Scheduled(cron = "0 40 4 * * ?")
    public void limpar() {

        this.gateway.limparHeartbeatsAnterioresA(LocalDateTime.now().minusDays(DIAS_HEARTBEAT));
        this.gateway.limparEventosAnterioresA(LocalDateTime.now().minusDays(DIAS_PROPAGANDA));
    }
}
