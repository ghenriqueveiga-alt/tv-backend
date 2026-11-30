package com.hvs.ws.back.domain.entity.usuario;

import com.hvs.ws.back.app.command.usuario.UsuarioSearchQuery;
import com.hvs.ws.back.domain.pagination.Pagination;

import java.util.Optional;

public interface UsuarioDomainGateway {

    Usuario create(Usuario aUsuario);

    Optional<Usuario> read(UsuarioId aId);

    Optional<Usuario> readByUuid(UsuarioUuid aUuid);

    Optional<Usuario> readByLogin(String aLogin);

    Pagination<Usuario> readAll(UsuarioSearchQuery aQuery);

    Usuario update(Usuario aUsuario);

    Usuario patch(Usuario aUsuario);

    void delete(Usuario aUsuario);
}
