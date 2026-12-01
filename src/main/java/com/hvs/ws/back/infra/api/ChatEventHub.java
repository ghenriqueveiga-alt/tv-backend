package com.hvs.ws.back.infra.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hvs.ws.back.app.output.chat.ChatLimpezaOutput;
import com.hvs.ws.back.app.output.chat.ChatMensagemOutput;
import com.hvs.ws.back.app.output.chat.ReadChatMensagensOutput;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Pub/sub em memória por SSE, separado por sala: cada linha vermelha recebe
 * somente os eventos do seu próprio chat. O histórico vem do banco via GET;
 * o SSE só entrega o que acontece depois da conexão. Instância única do
 * backend (sem broker).
 */
@Component
public class ChatEventHub {

    private final Map<String, List<SseEmitter>> inscritos = new ConcurrentHashMap<>();
    private final ObjectMapper json;

    public ChatEventHub(final ObjectMapper json) {

        this.json = json;
    }

    /** Abre a conexão de um inscrito da sala. Sem timeout: o EventSource renova sozinho. */
    public SseEmitter inscrever(final String aSala) {

        final String sala = ChatMensagem.normalizarSala(aSala);
        final List<SseEmitter> lista = this.inscritos.computeIfAbsent(sala, chave -> new CopyOnWriteArrayList<>());
        final var emitter = new SseEmitter(0L);
        emitter.onCompletion(() -> lista.remove(emitter));
        emitter.onTimeout(() -> lista.remove(emitter));
        emitter.onError(erro -> lista.remove(emitter));
        lista.add(emitter);
        enviar(emitter, lista, "conectado", "");

        return emitter;
    }

    /** Entrega a mensagem recém-gravada aos inscritos da sala dela. */
    public void publicar(final ChatMensagemOutput aMensagem) {

        this.publicarEvento(aMensagem.aSala(), "mensagem", aMensagem);
    }

    /** Avisa que uma mensagem existente foi moderada, para os clientes
     *  substituírem o texto sem precisar recarregar o histórico. */
    public void publicarAtualizacao(final ChatMensagemOutput aMensagem) {

        this.publicarEvento(aMensagem.aSala(), "mensagem-atualizada", aMensagem);
    }

    /** Avisa que várias mensagens foram moderadas (banimento em massa). */
    public void publicarMensagensAtualizadas(final String aSala,
                                             final ReadChatMensagensOutput aAtualizadas) {

        this.publicarEvento(aSala, "mensagens-atualizadas", aAtualizadas);
    }

    /** Avisa que o chat da sala foi limpo, inclusive para quem não tem conta. */
    public void publicarLimpeza(final ChatLimpezaOutput aLimpeza) {

        this.publicarEvento(aLimpeza.aSala(), "chat-limpo", aLimpeza);
    }

    /** Avisa que um banimento mudou. Cada cliente recarrega seu próprio status;
     *  o uuid da conta banida não é exposto no SSE público. */
    public void publicarBanimento(final String aSala) {

        this.publicarEvento(aSala, "chat-banimento", Map.of());
    }

    private void publicarEvento(final String aSala, final String aEvento, final Object aDados) {

        final List<SseEmitter> lista = this.inscritos.get(ChatMensagem.normalizarSala(aSala));
        if (lista == null || lista.isEmpty()) return;

        final String dados;
        try {
            dados = this.json.writeValueAsString(aDados);
        } catch (JsonProcessingException e) {
            return;
        }
        lista.forEach(emitter -> enviar(emitter, lista, aEvento, dados));
    }

    /** Keep-alive: proxy/servidor encerram conexão HTTP ociosa. */
    @Scheduled(fixedRate = 20000)
    public void heartbeat() {

        this.inscritos.forEach((sala, lista) -> lista.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().comment("ping"));
            } catch (IOException | IllegalStateException e) {
                lista.remove(emitter);
            }
        }));
    }

    private void enviar(final SseEmitter emitter, final List<SseEmitter> lista,
                        final String evento, final String dados) {

        try {
            emitter.send(SseEmitter.event().name(evento).data(dados));
        } catch (IOException | IllegalStateException e) {
            lista.remove(emitter);
        }
    }
}
