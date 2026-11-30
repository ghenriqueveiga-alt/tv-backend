package com.hvs.ws.back.app.command.metrica;

/** Leitura do relatório de propaganda: período, em dias. */
public record ReadRelatorioPropagandaCommand(Integer aDias) {

    public static ReadRelatorioPropagandaCommand from(final Integer aDias) {

        return new ReadRelatorioPropagandaCommand(aDias);
    }
}
