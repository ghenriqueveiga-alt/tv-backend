package com.hvs.ws.back.app.output.usuario;

import com.hvs.ws.back.domain.entity.usuario.Usuario;

public record CreateUsuarioOutput(Long id,
                                  String uuid,
                                  String message) {

    public static CreateUsuarioOutput from(final Usuario aUsuario) {

        return new CreateUsuarioOutput(
                aUsuario.getId().getValue(),
                aUsuario.getUuid().getValue(),
                "The Usuario with id: " + aUsuario.getUuid().getValue() + " has been successfully created.");
    }
}
