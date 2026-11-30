package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatBanimento;
import com.hvs.ws.back.domain.entity.chat.ChatBanimentoGateway;

import java.time.LocalDateTime;
import java.util.List;

public class ChatBanimentoGatewayImpl implements ChatBanimentoGateway {

    private final ChatBanimentoJpaRepository repository;

    public ChatBanimentoGatewayImpl(final ChatBanimentoJpaRepository repository) {

        this.repository = repository;
    }

    @Override
    public boolean estaBanido(final String aUsuarioUuid) {

        return aUsuarioUuid != null && !aUsuarioUuid.isBlank()
                && this.repository.existsById(aUsuarioUuid);
    }

    @Override
    public List<ChatBanimento> listar() {

        return this.repository.findAll().stream()
                .sorted((a, b) -> b.getCriadoEm().compareTo(a.getCriadoEm()))
                .map(ChatBanimentoEntity::toDomain)
                .toList();
    }

    @Override
    public ChatBanimento banir(final String aUsuarioUuid) {

        return this.repository.findById(aUsuarioUuid)
                .map(ChatBanimentoEntity::toDomain)
                .orElseGet(() -> this.repository.save(
                        new ChatBanimentoEntity(aUsuarioUuid, LocalDateTime.now())).toDomain());
    }

    @Override
    public void desbanir(final String aUsuarioUuid) {

        this.repository.deleteById(aUsuarioUuid);
    }
}
