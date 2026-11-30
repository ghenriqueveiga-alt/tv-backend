package com.hvs.ws.back.domain.entity.metrica;

import java.time.LocalDateTime;
import java.util.List;

public interface MetricaDomainGateway {

    void registrarHeartbeat(MetricaHeartbeat aHeartbeat);

    void registrarPropagandaEvento(MetricaPropagandaEvento aEvento);

    /** Espectadores distintos com batimento na janela (para "agora"). */
    long espectadoresDesde(LocalDateTime aDesde);

    List<EstadoContagem> espectadoresPorEstado(LocalDateTime aDesde);

    List<BlocoContagem> espectadoresPorBloco(LocalDateTime aDesde);

    /** Série temporal (bucket de minuto) de espectadores distintos. */
    List<AudienciaPonto> serieEspectadores(LocalDateTime aDesde);

    /** Relatório de propaganda do período, agregado por peça. */
    List<PropagandaMetrica> relatorioPropaganda(LocalDateTime aDesde);

    /** Remove batimentos antigos (retenção curta). */
    int limparHeartbeatsAnterioresA(LocalDateTime aAntesDe);

    /** Remove eventos de propaganda antigos (retenção longa). */
    int limparEventosAnterioresA(LocalDateTime aAntesDe);
}
