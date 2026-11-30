package com.hvs.ws.back.app.output.metrica;

import com.hvs.ws.back.domain.entity.metrica.AudienciaPonto;
import com.hvs.ws.back.domain.entity.metrica.BlocoContagem;
import com.hvs.ws.back.domain.entity.metrica.EstadoContagem;

import java.util.List;

/**
 * Painel de audiência: quem está no AR agora (janela curta), em que estado,
 * em qual bloco, e a série histórica da janela pedida.
 */
public record AudienciaOutput(long aEspectadoresAgora,
                              List<EstadoOutput> aPorEstado,
                              List<BlocoOutput> aPorBloco,
                              List<PontoOutput> aSerie) {

    public record EstadoOutput(String aEstado, long aEspectadores) {
    }

    public record BlocoOutput(long aBlocoId, String aProgramaNome, long aEspectadores) {
    }

    public record PontoOutput(String aBucket, long aEspectadores) {
    }

    public static AudienciaOutput from(final long aEspectadoresAgora,
                                       final List<EstadoContagem> aPorEstado,
                                       final List<BlocoContagem> aPorBloco,
                                       final List<AudienciaPonto> aSerie) {

        return new AudienciaOutput(
                aEspectadoresAgora,
                aPorEstado.stream()
                        .map(estado -> new EstadoOutput(estado.aEstado(), estado.aEspectadores()))
                        .toList(),
                aPorBloco.stream()
                        .map(bloco -> new BlocoOutput(
                                bloco.aBlocoId() != null ? bloco.aBlocoId() : 0L,
                                bloco.aProgramaNome(),
                                bloco.aEspectadores()))
                        .toList(),
                aSerie.stream()
                        .map(ponto -> new PontoOutput(ponto.aBucket(), ponto.aEspectadores()))
                        .toList());
    }
}
