package com.hvs.ws.back.app.output.usuario;

import com.hvs.ws.back.domain.entity.usuario.Usuario;

public record UpdateUsuarioOutput(Long id,
                                  String uuid,
                                  String message) {

    public static UpdateUsuarioOutput from(final Usuario aUsuario) {

        return new UpdateUsuarioOutput(
                aUsuario.getId().getValue(),
                aUsuario.getUuid().getValue(),
                "The Usuario with id: " + aUsuario.getUuid().getValue() + " has been successfully updated.");
    }
}
