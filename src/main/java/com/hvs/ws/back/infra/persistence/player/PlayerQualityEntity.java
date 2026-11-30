package com.hvs.ws.back.infra.persistence.player;

import com.hvs.ws.back.domain.entity.player.PlayerQuality;
import com.hvs.ws.back.domain.entity.player.PlayerQualitySetting;
import com.hvs.ws.back.infra.persistence.BasicEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_quality")
public class PlayerQualityEntity extends BasicEntity {

    @Id
    private Long id;
    private String codigo;

    public PlayerQualityEntity() {

    }

    public PlayerQualityEntity(final Long aId, final String aCodigo) {

        this.id = aId;
        this.codigo = aCodigo;
    }

    public static PlayerQualityEntity from(final PlayerQualitySetting aSetting) {

        return new PlayerQualityEntity(aSetting.getId(), aSetting.getQuality().getCode());
    }

    public PlayerQualitySetting toDomain() {

        final PlayerQuality quality = PlayerQuality.findByCode(this.codigo);

        // Linha antiga/invalida nao pode derrubar o player: volta para o original.
        return PlayerQualitySetting.from(quality == null ? PlayerQuality.ALTO : quality);
    }

    @Override
    public Long getId() {

        return this.id;
    }
}
