package com.hvs.ws.back.domain.entity.metrica;

import java.time.LocalDateTime;

/**
 * Batimento de audiência: o player avisa, de tempos em tempos, que continua
 * no ar (e em que estado está). A contagem de espectadores é feita por
 * SESSÃO distinta dentro da janela recente — um batimento perdido só faz o
 * espectador "some" depois de três intervalos perdidos.
 */
public final class MetricaHeartbeat {

    /** O vídeo principal (episódio) está na tela. */
    public static final String ESTADO_CONTEUDO = "conteudo";
    /** Slate de tempo livre / contagem, sem vídeo de propaganda na janela. */
    public static final String ESTADO_SLATE = "slate";
    /** Janela de propaganda do intervalo aberta. */
    public static final String ESTADO_PROPAGANDA = "propaganda";

    private final Long id;
    private final String sessaoId;
    private final Long blocoId;
    private final Long programaId;
    private final Integer pagina;
    private final String estado;
    private final LocalDateTime criadoEm;

    private MetricaHeartbeat(final Long aId,
                             final String aSessaoId,
                             final Long aBlocoId,
                             final Long aProgramaId,
                             final Integer aPagina,
                             final String aEstado,
                             final LocalDateTime aCriadoEm) {

        this.id = aId;
        this.sessaoId = aSessaoId;
        this.blocoId = aBlocoId;
        this.programaId = aProgramaId;
        this.pagina = aPagina;
        this.estado = aEstado;
        this.criadoEm = aCriadoEm;
    }

    public static MetricaHeartbeat de(final String aSessaoId,
                                      final Long aBlocoId,
                                      final Long aProgramaId,
                                      final Integer aPagina,
                                      final String aEstado) {

        return new MetricaHeartbeat(null, aSessaoId, aBlocoId, aProgramaId, aPagina, aEstado,
                LocalDateTime.now());
    }

    public static MetricaHeartbeat from(final Long aId,
                                        final String aSessaoId,
                                        final Long aBlocoId,
                                        final Long aProgramaId,
                                        final Integer aPagina,
                                        final String aEstado,
                                        final LocalDateTime aCriadoEm) {

        return new MetricaHeartbeat(aId, aSessaoId, aBlocoId, aProgramaId, aPagina, aEstado, aCriadoEm);
    }

    public Long getId() {
        return id;
    }

    public String getSessaoId() {
        return sessaoId;
    }

    public Long getBlocoId() {
        return blocoId;
    }

    public Long getProgramaId() {
        return programaId;
    }

    public Integer getPagina() {
        return pagina;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
