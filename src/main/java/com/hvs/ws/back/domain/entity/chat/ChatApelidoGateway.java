package com.hvs.ws.back.domain.entity.chat;

import java.util.Optional;

public interface ChatApelidoGateway {

    Optional<ChatApelido> findByUsuario(String aUsuarioUuid);

    ChatApelido save(ChatApelido aApelido);

    void deleteByUsuario(String aUsuarioUuid);
}
