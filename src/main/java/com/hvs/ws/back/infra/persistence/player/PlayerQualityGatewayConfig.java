package com.hvs.ws.back.infra.persistence.player;

import com.hvs.ws.back.domain.entity.player.PlayerQualityGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PlayerQualityGatewayConfig {

    @Bean
    public PlayerQualityGateway playerQualityGatewayBean(PlayerQualityJpaRepository repository) {

        return new PlayerQualityGatewayImpl(repository);
    }
}
