package com.hvs.ws.back.app.usecase.usuario;

import com.hvs.ws.back.app.command.usuario.ReadAllUsuarioCommand;
import com.hvs.ws.back.app.output.usuario.ReadAllUsuarioOutput;
import com.hvs.ws.back.domain.entity.usuario.Usuario;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import com.hvs.ws.back.domain.pagination.Pagination;
import com.hvs.ws.back.domain.validation.notification.Notification;
import io.vavr.control.Either;
import java.util.List;

public class ReadAllUsuarioUseCaseImpl extends ReadAllUsuarioUseCase {

    private final UsuarioDomainGateway gateway;

    public ReadAllUsuarioUseCaseImpl(UsuarioDomainGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public Either<Notification, ReadAllUsuarioOutput> execute(ReadAllUsuarioCommand aUsuarioCommand) {

        Pagination<Usuario> usuarioPagination = this.gateway.readAll(aUsuarioCommand.usuarioSearchQuery());
        List<Usuario> lista = usuarioPagination.aContent()
                .stream().filter(usuario -> !"Deleted".equals(usuario.getStatus().getDesc())).toList();

        if (!lista.isEmpty()) {
            return Either.right(ReadAllUsuarioOutput.from(Pagination.from(
                    usuarioPagination.aPageNumber(),
                    usuarioPagination.aTotalElements(),
                    usuarioPagination.aTotalPages(),
                    lista)));
        } else {
            return Either.left(Notification.create(new Error("No Usuario was found.")));
        }
    }
}
