package com.hvs.ws.back.domain.entity.player;

/**
 * Qualidade global do player. `altura`/`bitrate` nulos significam o arquivo
 * original (HD), que mantém byte ranges e não consome CPU de transcodificação.
 */
public enum PlayerQuality {

    BAIXO("baixo", 360, 250),
    MEDIO("medio", 480, 800),
    ALTO("alto", null, null);

    private final String code;
    private final Integer altura;
    private final Integer bitrate;

    PlayerQuality(final String aCode, final Integer aAltura, final Integer aBitrate) {

        this.code = aCode;
        this.altura = aAltura;
        this.bitrate = aBitrate;
    }

    public static PlayerQuality findByCode(final String aCode) {

        if (aCode != null) {
            for (PlayerQuality quality : values()) {
                if (aCode.equalsIgnoreCase(quality.getCode())) return quality;
            }
        }

        return null;
    }

    public String getCode() { return code; }
    public Integer getAltura() { return altura; }
    public Integer getBitrate() { return bitrate; }
}
