package com.hvs.ws.back.domain.entity.metrica;

/** Espectadores no ar agrupados por bloco (com o nome do programa, se houver). */
public record BlocoContagem(Long aBlocoId, String aProgramaNome, long aEspectadores) {
}
