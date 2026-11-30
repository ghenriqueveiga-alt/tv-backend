package com.hvs.ws.back.domain.entity.player;

/** Configuração global: uma única linha, com id fixo 1. */
public class PlayerQualitySetting {

    public static final Long ID = 1L;

    private final PlayerQuality quality;

    private PlayerQualitySetting(final PlayerQuality aQuality) {

        this.quality = aQuality;
    }

    public static PlayerQualitySetting from(final PlayerQuality aQuality) {

        return new PlayerQualitySetting(aQuality == null ? PlayerQuality.ALTO : aQuality);
    }

    public Long getId() {

        return ID;
    }

    public PlayerQuality getQuality() {

        return quality;
    }
}
