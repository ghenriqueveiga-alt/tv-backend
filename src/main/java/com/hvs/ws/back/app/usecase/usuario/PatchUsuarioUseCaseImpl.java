package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.PatchUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.PatchUsuarioOutput;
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

public class PatchUsuarioUseCaseImpl extends PatchUsuarioUseCase {

    private final UsuarioDomainGateway gateway;

    public PatchUsuarioUseCaseImpl(UsuarioDomainGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Either<Notification, PatchUsuarioOutput> execute(PatchUsuarioCommand aUsuarioCommand) {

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

            // senha null = mantem a atual; senha presente vai em texto puro
            // (o KC re-hasheia)
            final var usuario = Usuario.patch(aUsuarioCommand.status(),
                                            aUsuarioCommand.login() != null ? aUsuarioCommand.login().trim() : null,
                                            aUsuarioCommand.senha(),
                                            aUsuarioCommand.nome(),
                                            aUsuarioCommand.role(),
                                            usuarioDb.get());
            usuario.validate(notification);
            return notification.hasError() ? Left(notification) : patch(usuario);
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
    private Either<Notification, PatchUsuarioOutput> patch(final Usuario aUsuario) {

        return Try(() -> this.gateway.patch(aUsuario))
                .toEither().bimap(Notification::create, PatchUsuarioOutput::from);
    }
}
