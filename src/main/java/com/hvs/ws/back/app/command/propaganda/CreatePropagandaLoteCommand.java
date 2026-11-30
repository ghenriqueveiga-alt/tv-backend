package com.hvs.ws.back.app.command.propaganda;

import java.util.List;

/**
 * Cria a MESMA propaganda em vários dias de uma vez.
 *
 * Duas formas de escolher os dias:
 * <ul>
 *   <li>{@code aBlocoId + aDias}: replica no bloco de cada dia que esteja no
 *       mesmo horário (e mesma página da grade) do bloco base;</li>
 *   <li>{@code aBlocoIds}: lista explícita de blocos, sem resolução por dia.</li>
 * </ul>
 * Os dias aceitam o código ({@code SE, TE, QA, QI, SX, SA, DO}) ou a descrição
 * ({@code Segunda-feira} ... {@code Domingo}). Sem {@code aDias}, usa o dia do
 * próprio bloco base.
 */
public record CreatePropagandaLoteCommand(Long aBlocoId,
                                          List<String> aDias,
                                          List<Long> aBlocoIds,
                                          String aPosicaoCode,
                                          String aNome,
                                          Integer aDuracaoSeg,
                                          Long aArquivoId,
                                          String aUrlVideo,
                                          Integer aOrdem,
                                          Integer aPagina) {
}
