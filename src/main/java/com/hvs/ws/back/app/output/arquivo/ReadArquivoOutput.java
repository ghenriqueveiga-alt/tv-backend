package com.hvs.ws.back.app.output.arquivo;

import com.hvs.ws.back.domain.entity.arquivo.Arquivo;

public record ReadArquivoOutput(Long aId,
                                String aUuid,
                                String aStatusCode,
                                String aNome,
                                String aTipo,
                                Long aTamanho,
                                String aCaminho,
                                Long aDuracaoSeg) {

    public static ReadArquivoOutput from(final Arquivo aArquivo) {

        return new ReadArquivoOutput(
                aArquivo.getId().getValue(),
                aArquivo.getUuid().getValue(),
                aArquivo.getStatus().getCode(),
                aArquivo.getNome(),
                aArquivo.getTipo(),
                aArquivo.getTamanho(),
                aArquivo.getCaminho(),
                null);
    }

    public static ReadArquivoOutput fromSimple(final Arquivo aArquivo) {

        return new ReadArquivoOutput(
                aArquivo.getId().getValue(),
                aArquivo.getUuid().getValue(),
                aArquivo.getStatus().getCode(),
                null,
                null,
                null,
                null,
                null);
    }

    /** Duração lida no upload (ffprobe); não é coluna — só o upload devolve. */
    public ReadArquivoOutput comDuracao(final Long aDuracaoSeg) {

        return new ReadArquivoOutput(
                this.aId,
                this.aUuid,
                this.aStatusCode,
                this.aNome,
                this.aTipo,
                this.aTamanho,
                this.aCaminho,
                aDuracaoSeg);
    }
}
