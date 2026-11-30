package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.CreateUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.CreateUsuarioOutput;
import com.hvs.ws.back.domain.entity.usuario.Usuario;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import com.hvs.ws.back.domain.validation.notification.Erro;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.API;
import io.vavr.control.Either;
import jakarta.transaction.Transactional;
import static io.vavr.API.Try;

public class CreateUsuarioUseCaseImpl extends CreateUsuarioUseCase {

    private final UsuarioDomainGateway gateway;

    public CreateUsuarioUseCaseImpl(UsuarioDomainGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Either<Notification, CreateUsuarioOutput> execute(CreateUsuarioCommand aUsuarioCommand) {

        final var notification = Notification.create();

        if (aUsuarioCommand.login() != null &&
                this.gateway.readByLogin(aUsuarioCommand.login().trim()).isPresent()) {
            notification.append(new Erro("'login' is already in use"));
        }

        if (aUsuarioCommand.senha() == null || aUsuarioCommand.senha().isBlank()) {
            notification.append(new Erro("'senha' cannot be blank"));
        } else if (aUsuarioCommand.senha().trim().length() < 4) {
            notification.append(new Erro("'senha' must contain a minimum of 4 characters"));
        }

        // a senha vai em texto puro: quem hasheia e o Keycloak
        final var usuario = Usuario.create(aUsuarioCommand.login() != null ? aUsuarioCommand.login().trim() : null,
                                           aUsuarioCommand.senha(),
                                           aUsuarioCommand.nome(),
                                           aUsuarioCommand.role());
        usuario.validate(notification);

        return notification.hasError() ? API.Left(notification) : create(usuario);
    }

    @Transactional
    private Either<Notification, CreateUsuarioOutput> create(final Usuario aUsuario) {

        return Try(() -> this.gateway.create(aUsuario))
                .toEither().bimap(Notification::create, CreateUsuarioOutput::from);
    }
}
