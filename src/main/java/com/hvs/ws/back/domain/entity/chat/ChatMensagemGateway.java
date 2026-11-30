package com.hvs.ws.back.domain.entity.chat;

import java.util.List;
import java.util.Optional;

public interface ChatMensagemGateway {

    ChatMensagem create(ChatMensagem aMensagem);

    /** Últimas mensagens, em ordem cronológica (mais antiga primeiro). */
    List<ChatMensagem> readUltimas(int aLimite);

    /** Mensagens de uma conta, em ordem cronológica. */
    List<ChatMensagem> readPorUsuario(String aUsuarioUuid);

    Optional<ChatMensagem> findById(Long aId);

    /** Persiste a alteração feita pela moderação (texto + flag `apagada`). */
    ChatMensagem atualizar(ChatMensagem aMensagem);

    /** Marca como apagadas todas as mensagens da conta e devolve as alterações. */
    List<ChatMensagem> apagarPorUsuario(String aUsuarioUuid);

    /** Remove fisicamente todas as mensagens do chat. */
    void limpar();
}
