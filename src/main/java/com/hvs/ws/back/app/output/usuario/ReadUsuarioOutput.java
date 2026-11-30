package com.hvs.ws.back.app.output.usuario;

import com.hvs.ws.back.domain.entity.usuario.Usuario;

/**
 * JSON no formato esperado pelo front: nomes simples e sem a senha.
 */
public record ReadUsuarioOutput(Long id,
                                String uuid,
                                String statusDesc,
                                String login,
                                String nome,
                                String role) {

    public static ReadUsuarioOutput from(final Usuario aUsuario) {

        return new ReadUsuarioOutput(
                aUsuario.getId().getValue(),
                aUsuario.getUuid().getValue(),
                aUsuario.getStatus() != null ? aUsuario.getStatus().getDesc() : null,
                aUsuario.getLogin(),
                aUsuario.getNome(),
                aUsuario.getRole() != null ? aUsuario.getRole().getValue() : null);
    }

    public static ReadUsuarioOutput fromSimple(final Usuario aUsuario) {

        return new ReadUsuarioOutput(
                aUsuario.getId().getValue(),
                aUsuario.getUuid().getValue(),
                null,
                null,
                null,
                null);
    }
}
