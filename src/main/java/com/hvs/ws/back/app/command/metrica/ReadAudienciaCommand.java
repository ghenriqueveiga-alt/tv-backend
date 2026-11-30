package com.hvs.ws.back.app.command.metrica;

/** Leitura do painel de audiência: janela da série, em minutos. */
public record ReadAudienciaCommand(Integer aMinutos) {

    public static ReadAudienciaCommand from(final Integer aMinutos) {

        return new ReadAudienciaCommand(aMinutos);
    }
}
