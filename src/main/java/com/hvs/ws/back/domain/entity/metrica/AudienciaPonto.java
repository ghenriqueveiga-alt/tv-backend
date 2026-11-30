package com.hvs.ws.back.domain.entity.metrica;

/** Um ponto da série temporal de audiência (bucket de tempo + espectadores). */
public record AudienciaPonto(String aBucket, long aEspectadores) {
}
