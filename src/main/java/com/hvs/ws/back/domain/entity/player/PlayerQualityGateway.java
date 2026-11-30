package com.hvs.ws.back.domain.entity.player;

public interface PlayerQualityGateway {

    /** Sem linha gravada, devolve ALTO (o comportamento atual do player). */
    PlayerQualitySetting read();

    PlayerQualitySetting save(PlayerQualitySetting aSetting);
}
