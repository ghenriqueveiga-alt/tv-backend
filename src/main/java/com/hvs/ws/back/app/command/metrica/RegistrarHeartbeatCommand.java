package com.hvs.ws.back.app.command.metrica;

/** Um batimento de audiência enviado pelo player (a cada ~30 s por aba no ar). */
public record RegistrarHeartbeatCommand(String aSessaoId,
                                        Long aBlocoId,
                                        Long aProgramaId,
                                        Integer aPagina,
                                        String aEstado) {

    public static RegistrarHeartbeatCommand from(final String aSessaoId,
                                                 final Long aBlocoId,
                                                 final Long aProgramaId,
                                                 final Integer aPagina,
                                                 final String aEstado) {

        return new RegistrarHeartbeatCommand(aSessaoId, aBlocoId, aProgramaId, aPagina, aEstado);
    }
}
