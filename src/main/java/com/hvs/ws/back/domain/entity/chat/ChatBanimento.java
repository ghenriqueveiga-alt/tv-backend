package com.hvs.ws.back.domain.entity.chat;

import java.time.LocalDateTime;

/** Banimento de uma conta no chat. A conta continua válida no Keycloak;
 *  o `sub` do JWT é a chave, igual ao apelido personalizado. */
public record ChatBanimento(String aUsuarioUuid, LocalDateTime aCriadoEm) {
}
