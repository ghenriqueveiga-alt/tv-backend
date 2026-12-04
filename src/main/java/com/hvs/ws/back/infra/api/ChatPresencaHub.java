package com.hvs.ws.back.infra.api;

import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Presença em memória por sala do chat, como o {@link ChatEventHub}. O cliente
 * envia um heartbeat curto; a conta fica listada enquanto o último sinal for
 * recente. Cada linha vermelha tem sua própria lista, então não há mistura de
 * espectadores entre salas. Instância única do backend (sem broker).
 */
@Component
public class ChatPresencaHub {

    /** Tempo sem heartbeat até a conta sumir da lista (3 batidas perdidas). */
    private static final long TTL_MS = 45_000L;

    private final Map<String, Map<String, Presenca>> salas = new ConcurrentHashMap<>();

    /** Registra/renova a presença da conta na sala. */
    public void registrar(final String aSala,
                          final String aUsuarioUuid,
                          final String aApelido,
                          final boolean aAdmin) {

        if (aUsuarioUuid == null || aUsuarioUuid.isBlank()) return;

        final Map<String, Presenca> conectados = this.salas.computeIfAbsent(
                ChatMensagem.normalizarSala(aSala), chave -> new ConcurrentHashMap<>());
        conectados.put(aUsuarioUuid, new Presenca(
                aUsuarioUuid,
                aApelido == null || aApelido.isBlank() ? "Visitante" : aApelido,
                aAdmin,
                System.currentTimeMillis()));
    }

    /** Contas conectadas agora na sala: admins primeiro, depois por apelido. */
    public List<Presenca> listar(final String aSala) {

        final Map<String, Presenca> conectados =
                this.salas.get(ChatMensagem.normalizarSala(aSala));
        if (conectados == null || conectados.isEmpty()) return List.of();

        final long agora = System.currentTimeMillis();
        return conectados.values().stream()
                .filter(presenca -> agora - presenca.aVistoEm() <= TTL_MS)
                .sorted(Comparator.comparing(Presenca::aAdmin).reversed()
                        .thenComparing(presenca -> presenca.aApelido().toLowerCase()))
                .toList();
    }

    /** Remove contas cujo heartbeat parou (aba fechada, logout, rede caiu). */
    @Scheduled(fixedRate = 15_000)
    public void limpar() {

        final long agora = System.currentTimeMillis();
        this.salas.forEach((sala, conectados) -> {
            conectados.entrySet().removeIf(entrada -> agora - entrada.getValue().aVistoEm() > TTL_MS);
            if (conectados.isEmpty()) this.salas.remove(sala, conectados);
        });
    }

    public record Presenca(String aUsuarioUuid,
                           String aApelido,
                           boolean aAdmin,
                           long aVistoEm) {
    }
}
