package com.hvs.ws.back.app.usecase.player;

import com.hvs.ws.back.app.output.player.PlayerQualityOutput;
import com.hvs.ws.back.app.usecase.UseCase;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;

public abstract class ReadPlayerQualityUseCase extends UseCase<Void, Either<Notification, PlayerQualityOutput>> {
}
