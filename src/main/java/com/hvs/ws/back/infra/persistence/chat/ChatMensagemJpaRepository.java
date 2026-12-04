package com.hvs.ws.back.infra.persistence.chat;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMensagemJpaRepository extends JpaRepository<ChatMensagemEntity, Long> {

    /** Busca as últimas mensagens da sala do fim para o começo; o gateway inverte. */
    @Query("select c from ChatMensagemEntity c where c.sala = :sala order by c.criadoEm desc, c.id desc")
    List<ChatMensagemEntity> findUltimas(@Param("sala") String aSala, Pageable pageable);

    List<ChatMensagemEntity> findByUsuarioUuidAndSala(String aUsuarioUuid, String aSala);

    /** Limpa a sala sem tocar nas mensagens permanentes dos administradores. */
    @Modifying
    @Query("delete from ChatMensagemEntity c where c.sala = :sala and c.autorAdmin = false")
    void deleteBySalaAndAutorAdminFalse(@Param("sala") String aSala);
}
