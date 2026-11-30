package com.hvs.ws.back.app.command.propaganda;

public record CreatePropagandaCommand(Long aBlocoId,
                                      String aPosicaoCode,
                                      String aNome,
                                      Integer aDuracaoSeg,
                                      Long aArquivoId,
                                      String aUrlVideo,
                                      Integer aOrdem,
                                      Integer aPagina) {

    public static CreatePropagandaCommand from(final Long aBlocoId,
                                               final String aPosicaoCode,
                                               final String aNome,
                                               final Integer aDuracaoSeg,
                                               final Long aArquivoId,
                                               final String aUrlVideo,
                                               final Integer aOrdem,
                                               final Integer aPagina) {

        return new CreatePropagandaCommand(
                aBlocoId,
                aPosicaoCode,
                aNome,
                aDuracaoSeg,
                aArquivoId,
                aUrlVideo,
                aOrdem,
                aPagina);
    }
}
