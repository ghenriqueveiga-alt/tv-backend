package com.hvs.ws.back.app.output.usuario;

import com.hvs.ws.back.domain.entity.usuario.Usuario;

public record PatchUsuarioOutput(Long id,
                                 String uuid,
                                 String message) {

    public static PatchUsuarioOutput from(final Usuario aUsuario) {

        return new PatchUsuarioOutput(
                aUsuario.getId().getValue(),
                aUsuario.getUuid().getValue(),
                "The Usuario with id: " + aUsuario.getUuid().getValue() + " has been successfully patched.");
    }
}
