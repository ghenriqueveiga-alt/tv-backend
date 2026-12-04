package com.hvs.ws.back.domain.entity.chat;

import java.util.List;
import java.util.Optional;

public interface ChatMensagemGateway {

    ChatMensagem create(ChatMensagem aMensagem);

    /** Últimas mensagens de uma sala, em ordem cronológica (mais antiga primeiro). */
    List<ChatMensagem> readUltimas(int aLimite, String aSala);

    /** Mensagens de uma conta em uma sala, em ordem cronológica. */
    List<ChatMensagem> readPorUsuario(String aUsuarioUuid, String aSala);

    Optional<ChatMensagem> findById(Long aId);

    /** Persiste a alteração feita pela moderação (texto + flag `apagada`). */
    ChatMensagem atualizar(ChatMensagem aMensagem);

    /** Marca como apagadas as mensagens da conta na sala e devolve as alterações.
     *  Mensagens de administradores são preservadas. */
    List<ChatMensagem> apagarPorUsuario(String aUsuarioUuid, String aSala);

    /** Remove fisicamente todas as mensagens de uma sala, inclusive as de admin. */
    void limpar(String aSala);
}
