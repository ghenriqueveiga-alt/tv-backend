package com.hvs.ws.back.app.usecase.player;

import com.hvs.ws.back.domain.entity.player.PlayerQualityGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PlayerQualityUseCaseConfig {

    @Bean
    public ReadPlayerQualityUseCase readPlayerQualityUseCaseBean(PlayerQualityGateway gateway) {

        return new ReadPlayerQualityUseCaseImpl(gateway);
    }

    @Bean
    public UpdatePlayerQualityUseCase updatePlayerQualityUseCaseBean(PlayerQualityGateway gateway) {

        return new UpdatePlayerQualityUseCaseImpl(gateway);
    }
}
