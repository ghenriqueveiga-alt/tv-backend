package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.domain.entity.chat.ChatMensagemGateway;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ChatMensagemGatewayImpl implements ChatMensagemGateway {

    private final ChatMensagemJpaRepository repository;

    public ChatMensagemGatewayImpl(ChatMensagemJpaRepository repository) {

        this.repository = repository;
    }

    @Override
    public ChatMensagem create(final ChatMensagem aMensagem) {

        return this.repository.save(ChatMensagemEntity.from(aMensagem)).toDomain();
    }

    @Override
    public List<ChatMensagem> readUltimas(final int aLimite, final String aSala) {

        final String sala = ChatMensagem.normalizarSala(aSala);
        final var entidades = this.repository.findUltimas(sala,
                PageRequest.of(0, Math.max(1, Math.min(aLimite, 200))));
        final var mensagens = new ArrayList<ChatMensagem>(entidades.size());
        for (int i = entidades.size() - 1; i >= 0; i--) {
            mensagens.add(entidades.get(i).toDomain());
        }

        return mensagens;
    }

    @Override
    public List<ChatMensagem> readPorUsuario(final String aUsuarioUuid, final String aSala) {

        if (aUsuarioUuid == null || aUsuarioUuid.isBlank()) return List.of();

        return this.repository.findByUsuarioUuidAndSala(aUsuarioUuid, ChatMensagem.normalizarSala(aSala)).stream()
                .map(ChatMensagemEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<ChatMensagem> findById(final Long aId) {

        return this.repository.findById(aId).map(ChatMensagemEntity::toDomain);
    }

    @Override
    public ChatMensagem atualizar(final ChatMensagem aMensagem) {

        return this.repository.save(ChatMensagemEntity.from(aMensagem)).toDomain();
    }

    @Override
    public List<ChatMensagem> apagarPorUsuario(final String aUsuarioUuid, final String aSala) {

        if (aUsuarioUuid == null || aUsuarioUuid.isBlank()) return List.of();

        final String sala = ChatMensagem.normalizarSala(aSala);
        final var apagadas = this.repository.findByUsuarioUuidAndSala(aUsuarioUuid, sala).stream()
                .filter(mensagem -> !mensagem.toDomain().aAutorAdmin())
                .map(mensagem -> ChatMensagemEntity.from(mensagem.toDomain().apagar()))
                .toList();

        return this.repository.saveAll(apagadas).stream()
                .map(ChatMensagemEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void limpar(final String aSala) {

        this.repository.deleteBySalaAndAutorAdminFalse(ChatMensagem.normalizarSala(aSala));
    }
}
