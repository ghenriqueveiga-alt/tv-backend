package com.hvs.ws.back.domain.entity.metrica;

/**
 * Métricas de uma propaganda num período: impressões (sessões distintas que
 * viram a peça começar), conclusões e quartis assistidos.
 */
public record PropagandaMetrica(Long aPropagandaId,
                                String aNome,
                                long aImpressoes,
                                long aConclusoes,
                                long aQ25,
                                long aQ50,
                                long aQ75) {
}
