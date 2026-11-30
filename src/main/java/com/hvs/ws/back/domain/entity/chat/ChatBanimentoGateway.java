package com.hvs.ws.back.domain.entity.chat;

import java.util.List;

public interface ChatBanimentoGateway {

    boolean estaBanido(String aUsuarioUuid);

    List<ChatBanimento> listar();

    /** Idempotente: banir duas vezes mantém a data original. */
    ChatBanimento banir(String aUsuarioUuid);

    void desbanir(String aUsuarioUuid);
}
