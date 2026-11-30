package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatApelido;
import com.hvs.ws.back.domain.entity.chat.ChatApelidoGateway;

import java.util.Optional;

public class ChatApelidoGatewayImpl implements ChatApelidoGateway {

    private final ChatApelidoJpaRepository repository;

    public ChatApelidoGatewayImpl(final ChatApelidoJpaRepository repository) {

        this.repository = repository;
    }

    @Override
    public Optional<ChatApelido> findByUsuario(final String aUsuarioUuid) {

        return this.repository.findById(aUsuarioUuid).map(ChatApelidoEntity::toDomain);
    }

    @Override
    public ChatApelido save(final ChatApelido aApelido) {

        return this.repository.save(ChatApelidoEntity.from(aApelido)).toDomain();
    }

    @Override
    public void deleteByUsuario(final String aUsuarioUuid) {

        this.repository.deleteById(aUsuarioUuid);
    }
}
