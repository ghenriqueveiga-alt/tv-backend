package com.hvs.ws.back.app.command.metrica;

/** Evento de exibição de propaganda (início, quartil ou conclusão). */
public record RegistrarPropagandaCommand(String aSessaoId,
                                         Long aPropagandaId,
                                         Long aBlocoId,
                                         String aEvento) {

    public static RegistrarPropagandaCommand from(final String aSessaoId,
                                                  final Long aPropagandaId,
                                                  final Long aBlocoId,
                                                  final String aEvento) {

        return new RegistrarPropagandaCommand(aSessaoId, aPropagandaId, aBlocoId, aEvento);
    }
}
