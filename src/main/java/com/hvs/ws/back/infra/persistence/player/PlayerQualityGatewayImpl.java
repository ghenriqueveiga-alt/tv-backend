package com.hvs.ws.back.infra.persistence.player;

import com.hvs.ws.back.domain.entity.player.PlayerQuality;
import com.hvs.ws.back.domain.entity.player.PlayerQualityGateway;
import com.hvs.ws.back.domain.entity.player.PlayerQualitySetting;

public class PlayerQualityGatewayImpl implements PlayerQualityGateway {

    private final PlayerQualityJpaRepository repository;

    public PlayerQualityGatewayImpl(final PlayerQualityJpaRepository repository) {

        this.repository = repository;
    }

    @Override
    public PlayerQualitySetting read() {

        return this.repository.findById(PlayerQualitySetting.ID)
                .map(PlayerQualityEntity::toDomain)
                .orElseGet(() -> PlayerQualitySetting.from(PlayerQuality.ALTO));
    }

    @Override
    public PlayerQualitySetting save(final PlayerQualitySetting aSetting) {

        return this.repository.save(PlayerQualityEntity.from(aSetting)).toDomain();
    }
}
