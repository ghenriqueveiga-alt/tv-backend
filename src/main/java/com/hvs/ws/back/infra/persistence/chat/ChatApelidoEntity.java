package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatApelido;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_apelido")
public class ChatApelidoEntity {

    @Id
    @Column(name = "usuario_uuid", nullable = false, length = 255)
    private String usuarioUuid;

    @Column(name = "apelido", nullable = false, length = ChatMensagem.APELIDO_MAX)
    private String apelido;

    public ChatApelidoEntity() {

    }

    public ChatApelidoEntity(final String aUsuarioUuid, final String aApelido) {

        this.usuarioUuid = aUsuarioUuid;
        this.apelido = aApelido;
    }

    public static ChatApelidoEntity from(final ChatApelido aApelido) {

        return new ChatApelidoEntity(aApelido.aUsuarioUuid(), aApelido.aApelido());
    }

    public ChatApelido toDomain() {

        return new ChatApelido(this.usuarioUuid, this.apelido);
    }
}
