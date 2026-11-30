package com.hvs.ws.back.app.output.player;

import com.hvs.ws.back.domain.entity.player.PlayerQuality;
import com.hvs.ws.back.domain.entity.player.PlayerQualitySetting;

/**
 * `aAltura`/`aBitrate` nulos = arquivo original (HD). O frontend usa estes
 * campos para montar a URL do stream, sem duplicar a tabela de qualidade.
 */
public record PlayerQualityOutput(String aCodigo, Integer aAltura, Integer aBitrate) {

    public static PlayerQualityOutput from(final PlayerQualitySetting aSetting) {

        final PlayerQuality quality = aSetting.getQuality();

        return new PlayerQualityOutput(quality.getCode(), quality.getAltura(), quality.getBitrate());
    }
}
