package com.hvs.ws.back.infra.persistence.chat;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChatMensagemJpaRepository extends JpaRepository<ChatMensagemEntity, Long> {

    /** Busca as últimas mensagens do fim para o começo; o gateway inverte. */
    @Query("select c from ChatMensagemEntity c order by c.criadoEm desc, c.id desc")
    List<ChatMensagemEntity> findUltimas(Pageable pageable);

    List<ChatMensagemEntity> findByUsuarioUuid(String aUsuarioUuid);
}
