package com.hvs.ws.back.app.usecase.player;

import com.hvs.ws.back.app.output.player.PlayerQualityOutput;
import com.hvs.ws.back.domain.entity.player.PlayerQualityGateway;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public class ReadPlayerQualityUseCaseImpl extends ReadPlayerQualityUseCase {

    private final PlayerQualityGateway gateway;

    public ReadPlayerQualityUseCaseImpl(final PlayerQualityGateway gateway) {

        this.gateway = gateway;
    }

    @Override
    public Either<Notification, PlayerQualityOutput> execute(final Void aIn) {

        return Either.right(PlayerQualityOutput.from(this.gateway.read()));
    }
}
