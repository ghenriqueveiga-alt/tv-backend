package com.hvs.ws.back.app.output.metrica;

import com.hvs.ws.back.domain.entity.metrica.PropagandaMetrica;

import java.util.List;

/** Relatório de propaganda do período: impressões, conclusões e quartis. */
public record RelatorioPropagandaOutput(List<PropagandaOutput> aPropagandas) {

    public record PropagandaOutput(long aPropagandaId,
                                   String aNome,
                                   long aImpressoes,
                                   long aConclusoes,
                                   long aQ25,
                                   long aQ50,
                                   long aQ75,
                                   double aTaxaConclusao) {
    }

    public static RelatorioPropagandaOutput from(final List<PropagandaMetrica> aMetricas) {

        return new RelatorioPropagandaOutput(
                aMetricas.stream()
                        .map(metrica -> new PropagandaOutput(
                                metrica.aPropagandaId() != null ? metrica.aPropagandaId() : 0L,
                                metrica.aNome(),
                                metrica.aImpressoes(),
                                metrica.aConclusoes(),
                                metrica.aQ25(),
                                metrica.aQ50(),
                                metrica.aQ75(),
                                metrica.aImpressoes() > 0
                                        ? (double) metrica.aConclusoes() / metrica.aImpressoes()
                                        : 0d))
                        .toList());
    }
}
