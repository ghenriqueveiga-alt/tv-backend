package com.hvs.ws.back.app.usecase.player;

import com.hvs.ws.back.app.command.player.UpdatePlayerQualityCommand;
import com.hvs.ws.back.app.output.player.PlayerQualityOutput;
import com.hvs.ws.back.domain.entity.player.PlayerQuality;
import com.hvs.ws.back.domain.entity.player.PlayerQualityGateway;
import com.hvs.ws.back.domain.entity.player.PlayerQualitySetting;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;

import static io.vavr.API.Try;

public class UpdatePlayerQualityUseCaseImpl extends UpdatePlayerQualityUseCase {

    private final PlayerQualityGateway gateway;

    public UpdatePlayerQualityUseCaseImpl(final PlayerQualityGateway gateway) {

        this.gateway = gateway;
    }

    @Override
    public Either<Notification, PlayerQualityOutput> execute(final UpdatePlayerQualityCommand aIn) {

        final PlayerQuality quality = aIn == null ? null : PlayerQuality.findByCode(aIn.aCodigo());

        if (quality == null) {
            return Either.left(Notification.create(new Erro("Qualidade inválida. Use baixo, medio ou alto.")));
        }

        return salvar(PlayerQualitySetting.from(quality));
    }

    @Transactional
    private Either<Notification, PlayerQualityOutput> salvar(final PlayerQualitySetting aSetting) {

        return Try(() -> this.gateway.save(aSetting))
                .toEither()
                .bimap(Notification::create, setting -> PlayerQualityOutput.from(setting));
    }
}
