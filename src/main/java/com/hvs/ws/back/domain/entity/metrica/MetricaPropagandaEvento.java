package com.hvs.ws.back.domain.entity.metrica;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Evento de exibição de propaganda: a peça entrou na tela, atingiu um
 * quartil da duração ou terminou. A fila do intervalo é comandada pelo
 * relógio da grade, então o player sabe o progresso sem precisar inspecionar
 * o iframe do YouTube.
 */
public final class MetricaPropagandaEvento {

    /** A peça entrou na janela de propaganda. */
    public static final String EVENTO_INICIO = "inicio";
    /** 25%, 50% e 75% da duração assistidos. */
    public static final String EVENTO_Q25 = "q25";
    public static final String EVENTO_Q50 = "q50";
    public static final String EVENTO_Q75 = "q75";
    /** A peça rodou até o fim (ou quase) naquela exibição. */
    public static final String EVENTO_CONCLUSAO = "conclusao";

    public static final List<String> EVENTOS =
            List.of(EVENTO_INICIO, EVENTO_Q25, EVENTO_Q50, EVENTO_Q75, EVENTO_CONCLUSAO);

    private final Long id;
    private final String sessaoId;
    private final Long propagandaId;
    private final Long blocoId;
    private final String evento;
    private final LocalDateTime criadoEm;

    private MetricaPropagandaEvento(final Long aId,
                                    final String aSessaoId,
                                    final Long aPropagandaId,
                                    final Long aBlocoId,
                                    final String aEvento,
                                    final LocalDateTime aCriadoEm) {

        this.id = aId;
        this.sessaoId = aSessaoId;
        this.propagandaId = aPropagandaId;
        this.blocoId = aBlocoId;
        this.evento = aEvento;
        this.criadoEm = aCriadoEm;
    }

    public static MetricaPropagandaEvento de(final String aSessaoId,
                                             final Long aPropagandaId,
                                             final Long aBlocoId,
                                             final String aEvento) {

        return new MetricaPropagandaEvento(null, aSessaoId, aPropagandaId, aBlocoId, aEvento,
                LocalDateTime.now());
    }

    public static MetricaPropagandaEvento from(final Long aId,
                                               final String aSessaoId,
                                               final Long aPropagandaId,
                                               final Long aBlocoId,
                                               final String aEvento,
                                               final LocalDateTime aCriadoEm) {

        return new MetricaPropagandaEvento(aId, aSessaoId, aPropagandaId, aBlocoId, aEvento, aCriadoEm);
    }

    public Long getId() {
        return id;
    }

    public String getSessaoId() {
        return sessaoId;
    }

    public Long getPropagandaId() {
        return propagandaId;
    }

    public Long getBlocoId() {
        return blocoId;
    }

    public String getEvento() {
        return evento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
