package com.hvs.ws.back.infra.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hvs.ws.back.app.output.player.PlayerQualityOutput;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** SSE da qualidade global: o admin altera e todos os espectadores trocam
 *  a URL do stream sem recarregar a página. */
@Component
public class PlayerQualityEventHub {

    private final List<SseEmitter> inscritos = new CopyOnWriteArrayList<>();
    private final ObjectMapper json;

    public PlayerQualityEventHub(final ObjectMapper json) {

        this.json = json;
    }

    public SseEmitter inscrever() {

        final var emitter = new SseEmitter(0L);
        emitter.onCompletion(() -> inscritos.remove(emitter));
        emitter.onTimeout(() -> inscritos.remove(emitter));
        emitter.onError(erro -> inscritos.remove(emitter));
        inscritos.add(emitter);
        enviar(emitter, "conectado", "");

        return emitter;
    }

    public void publicar(final PlayerQualityOutput aQualidade) {

        final String dados;
        try {
            dados = this.json.writeValueAsString(aQualidade);
        } catch (JsonProcessingException e) {
            return;
        }
        inscritos.forEach(emitter -> enviar(emitter, "qualidade", dados));
    }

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
