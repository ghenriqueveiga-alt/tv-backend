package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.UpdateUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.UpdateUsuarioOutput;
import com.hvs.ws.back.domain.entity.usuario.Usuario;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import com.hvs.ws.back.domain.entity.usuario.UsuarioId;
import com.hvs.ws.back.domain.entity.usuario.UsuarioUuid;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;
import java.util.Optional;
import static io.vavr.API.Left;
import static io.vavr.API.Try;

public class UpdateUsuarioUseCaseImpl extends UpdateUsuarioUseCase {

    private final UsuarioDomainGateway gateway;

    public UpdateUsuarioUseCaseImpl(UsuarioDomainGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Either<Notification, UpdateUsuarioOutput> execute(UpdateUsuarioCommand aUsuarioCommand) {

        Optional<Usuario> usuarioDb;

        if (aUsuarioCommand.id() != null) {
            usuarioDb = this.gateway.read(UsuarioId.from(aUsuarioCommand.id()));
        } else {
            usuarioDb = this.gateway.readByUuid(UsuarioUuid.from(aUsuarioCommand.uuid()));
        }

        if (usuarioDb.isPresent()) {
            final var notification = Notification.create();

            if (aUsuarioCommand.login() != null) {
                final var loginTrim = aUsuarioCommand.login().trim();
                this.gateway.readByLogin(loginTrim)
                        .filter(db -> !db.getUuid().getValue().equals(usuarioDb.get().getUuid().getValue()))
                        .ifPresent(db -> notification.append(new Erro("'login' is already in use")));
            }

            if (aUsuarioCommand.senha() != null && aUsuarioCommand.senha().trim().length() < 4) {
                notification.append(new Erro("'senha' must contain a minimum of 4 characters"));
            }

            // senha null = mantem a atual (o KC nao expoe o hash); senha presente
            // vai em texto puro e o KC re-hasheia
            final var usuario = Usuario.update(usuarioDb.get().getId().getValue(),
                                             usuarioDb.get().getUuid().getValue(),
                                             aUsuarioCommand.status() != null
                                                     ? aUsuarioCommand.status()
                                                     : usuarioDb.get().getStatus().getCode(),
                                             aUsuarioCommand.login() != null ? aUsuarioCommand.login().trim() : null,
                                             aUsuarioCommand.senha(),
                                             aUsuarioCommand.nome(),
                                             aUsuarioCommand.role());
            usuario.validate(notification);
            return notification.hasError() ? Left(notification) : update(usuario);
        } else {
            String responseId;

            if (aUsuarioCommand.id() != null) {
                responseId = String.valueOf(aUsuarioCommand.id());
            } else {
                responseId = aUsuarioCommand.uuid();
            }

            return Either.left(Notification.create(new Error("The Usuario with id: " + responseId + " could not be found.")));
        }
    }

    @Transactional
    private Either<Notification, UpdateUsuarioOutput> update(final Usuario aUsuario) {

        return Try(() -> this.gateway.update(aUsuario))
                .toEither().bimap(Notification::create, UpdateUsuarioOutput::from);
    }
}
