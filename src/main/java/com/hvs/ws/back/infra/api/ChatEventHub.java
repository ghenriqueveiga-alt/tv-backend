package com.hvs.ws.back.infra.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hvs.ws.back.app.output.chat.ChatLimpezaOutput;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.app.output.chat.ReadChatMensagensOutput;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Pub/sub em memória por SSE: todo espectador inscrito recebe cada mensagem
 * nova do chat. O histórico vem do banco via GET; o SSE só entrega o que
 * acontece depois da conexão. Instância única do backend (sem broker).
 */
@Component
public class ChatEventHub {

    private final List<SseEmitter> inscritos = new CopyOnWriteArrayList<>();
    private final ObjectMapper json;

    public ChatEventHub(final ObjectMapper json) {

        this.json = json;
    }

    /** Abre a conexão de um inscrito. Sem timeout: o EventSource renova sozinho. */
    public SseEmitter inscrever() {

        final var emitter = new SseEmitter(0L);
        emitter.onCompletion(() -> inscritos.remove(emitter));
        emitter.onTimeout(() -> inscritos.remove(emitter));
        emitter.onError(erro -> inscritos.remove(emitter));
        inscritos.add(emitter);
        enviar(emitter, "conectado", "");

        return emitter;
    }

    /** Entrega a mensagem recém-gravada a todos os inscritos. */
    public void publicar(final ChatMensagemOutput aMensagem) {

        this.publicarEvento("mensagem", aMensagem);
    }

    /** Avisa que uma mensagem existente foi moderada, para os clientes
     *  substituírem o texto sem precisar recarregar o histórico. */
    public void publicarAtualizacao(final ChatMensagemOutput aMensagem) {

        this.publicarEvento("mensagem-atualizada", aMensagem);
    }

    /** Avisa que várias mensagens foram moderadas (banimento em massa). */
    public void publicarMensagensAtualizadas(final ReadChatMensagensOutput aAtualizadas) {

        this.publicarEvento("mensagens-atualizadas", aAtualizadas);
    }

    /** Avisa que o chat foi todo limpo, inclusive para quem não tem conta. */
    public void publicarLimpeza(final ChatLimpezaOutput aLimpeza) {

        this.publicarEvento("chat-limpo", aLimpeza);
    }

    /** Avisa que um banimento mudou. Cada cliente recarrega seu próprio status;
     *  o uuid da conta banida não é exposto no SSE público. */
    public void publicarBanimento() {

        this.publicarEvento("chat-banimento", Map.of());
    }

    private void publicarEvento(final String aEvento, final Object aDados) {

        final String dados;
        try {
            dados = this.json.writeValueAsString(aDados);
        } catch (JsonProcessingException e) {
            return;
        }
        inscritos.forEach(emitter -> enviar(emitter, aEvento, dados));
    }

    /** Keep-alive: proxy/servidor encerram conexão HTTP ociosa. */
    @Scheduled(fixedRate = 20000)
    public void heartbeat() {

        inscritos.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().comment("ping"));
            } catch (IOException | IllegalStateException e) {
                inscritos.remove(emitter);
            }
        });
    }

    private void enviar(final SseEmitter emitter, final String evento, final String dados) {

        try {
            emitter.send(SseEmitter.event().name(evento).data(dados));
        } catch (IOException | IllegalStateException e) {
            inscritos.remove(emitter);
        }
    }
}
