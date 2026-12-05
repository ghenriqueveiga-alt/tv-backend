package com.hvs.ws.back.infra.persistence.chat;

import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import com.hvs.ws.back.infra.persistence.BasicEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_mensagem")
public class ChatMensagemEntity extends BasicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Sala do chat: uma por linha vermelha. DEFAULT 'geral' mantém as
    // mensagens antigas visíveis no ao-vivo comum após o update do schema.
    @Column(name = "sala", nullable = false, length = ChatMensagem.SALA_MAX,
            columnDefinition = "VARCHAR(100) DEFAULT 'geral'")
    private String sala;

    @Column(name = "apelido", nullable = false, length = ChatMensagem.APELIDO_MAX)
    private String apelido;

    @Column(name = "texto", nullable = false, length = ChatMensagem.TEXTO_MAX)
    private String texto;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    // DEFAULT 0 evita erro do hibernate ddl-auto=update em tabela já populada.
    @Column(name = "apagada", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean apagada;

    // Nullable: mensagens gravadas antes do banimento por mensagem não têm autor.
    @Column(name = "usuario_uuid", length = 255)
    private String usuarioUuid;

    // Mensagens de admin não exibem botão de banimento no chat.
    @Column(name = "autor_admin", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private boolean autorAdmin;

    // Texto anterior à moderação; permite desfazer a exclusão. Null nas
    // mensagens apagadas antes desta coluna existir.
    @Column(name = "texto_original", length = ChatMensagem.TEXTO_MAX)
    private String textoOriginal;

    public ChatMensagemEntity() {
    }

    public static ChatMensagemEntity from(final ChatMensagem aMensagem) {

        final var entity = new ChatMensagemEntity();
        entity.id = aMensagem.aId();
        entity.sala = aMensagem.aSala();
        entity.apelido = aMensagem.aApelido();
        entity.texto = aMensagem.aTexto();
        entity.criadoEm = aMensagem.aCriadoEm();
        entity.apagada = aMensagem.aApagada();
        entity.usuarioUuid = aMensagem.aUsuarioUuid();
        entity.autorAdmin = aMensagem.aAutorAdmin();
        entity.textoOriginal = aMensagem.aTextoOriginal();

        return entity;
    }

    public ChatMensagem toDomain() {

        return new ChatMensagem(this.id, this.sala, this.apelido, this.texto,
                this.criadoEm, this.apagada, this.usuarioUuid, this.autorAdmin,
                this.textoOriginal);
    }

    @Override
    public Long getId() {
        return this.id;
    }
}
