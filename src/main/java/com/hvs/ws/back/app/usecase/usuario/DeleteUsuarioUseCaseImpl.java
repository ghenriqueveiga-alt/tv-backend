package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.DeleteUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.DeleteUsuarioOutput;
import com.hvs.ws.back.domain.entity.usuario.Usuario;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import com.hvs.ws.back.domain.entity.usuario.UsuarioId;
import com.hvs.ws.back.domain.entity.usuario.UsuarioUuid;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import java.util.Optional;
import static io.vavr.API.Try;

public class DeleteUsuarioUseCaseImpl extends DeleteUsuarioUseCase {

    private final UsuarioDomainGateway gateway;

    public DeleteUsuarioUseCaseImpl(UsuarioDomainGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Either<Notification, DeleteUsuarioOutput> execute(DeleteUsuarioCommand aUsuarioCommand) {

        Optional<Usuario> usuarioDb;

        if (aUsuarioCommand.id() != null) {
            usuarioDb = this.gateway.read(UsuarioId.from(aUsuarioCommand.id()));
        } else {
            usuarioDb = this.gateway.readByUuid(UsuarioUuid.from(aUsuarioCommand.uuid()));
        }

        if (usuarioDb.isPresent()) {
            this.gateway.delete(usuarioDb.get());
            return Try(usuarioDb::get)
                    .toEither().bimap(Notification::create, DeleteUsuarioOutput::from);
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
}
