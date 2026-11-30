package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatBanimento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_banimento")
public class ChatBanimentoEntity {

    @Id
    @Column(name = "usuario_uuid", nullable = false, length = 255)
    private String usuarioUuid;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    public ChatBanimentoEntity() {

    }

    public ChatBanimentoEntity(final String aUsuarioUuid, final LocalDateTime aCriadoEm) {

        this.usuarioUuid = aUsuarioUuid;
        this.criadoEm = aCriadoEm;
    }

    public static ChatBanimentoEntity from(final ChatBanimento aBanimento) {

        return new ChatBanimentoEntity(aBanimento.aUsuarioUuid(), aBanimento.aCriadoEm());
    }

    public ChatBanimento toDomain() {

        return new ChatBanimento(this.usuarioUuid, this.criadoEm);
    }

    public LocalDateTime getCriadoEm() {

        return this.criadoEm;
    }
}
