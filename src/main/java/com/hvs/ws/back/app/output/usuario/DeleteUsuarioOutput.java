package com.hvs.ws.back.app.output.usuario;

import com.hvs.ws.back.domain.entity.usuario.Usuario;

public record DeleteUsuarioOutput(Long id,
                                  String uuid,
                                  String message) {

    public static DeleteUsuarioOutput from(final Usuario aUsuario) {

        return new DeleteUsuarioOutput(
                aUsuario.getId().getValue(),
                aUsuario.getUuid().getValue(),
                "The Usuario with id: " + aUsuario.getUuid().getValue() + " has been successfully deleted.");
    }
}
