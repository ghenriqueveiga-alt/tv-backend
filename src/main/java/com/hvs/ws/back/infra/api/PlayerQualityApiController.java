package com.hvs.ws.back.infra.api;

import com.hvs.ws.back.app.command.player.UpdatePlayerQualityCommand;
import com.hvs.ws.back.app.usecase.player.ReadPlayerQualityUseCase;
import com.hvs.ws.back.app.usecase.player.UpdatePlayerQualityUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/player-quality")
public class PlayerQualityApiController {

    private final ReadPlayerQualityUseCase readPlayerQualityUseCase;
    private final UpdatePlayerQualityUseCase updatePlayerQualityUseCase;
    private final PlayerQualityEventHub eventos;

    public PlayerQualityApiController(final ReadPlayerQualityUseCase readPlayerQualityUseCase,
                                      final UpdatePlayerQualityUseCase updatePlayerQualityUseCase,
                                      final PlayerQualityEventHub eventos) {

        this.readPlayerQualityUseCase = readPlayerQualityUseCase;
        this.updatePlayerQualityUseCase = updatePlayerQualityUseCase;
        this.eventos = eventos;
    }

    /** Qualidade atual: pública, para todo espectador saber qual stream usar. */
    @GetMapping
    public ResponseEntity<?> ler() {

        return this.readPlayerQualityUseCase.execute(null)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Somente admin (SecurityConfig): grava e avisa todos por SSE. */
    @PutMapping
    public ResponseEntity<?> alterar(@RequestBody UpdatePlayerQualityCommand aInput) {

        return this.updatePlayerQualityUseCase.execute(aInput)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> {
                            this.eventos.publicar(success);
                            return new ResponseEntity<>(success, HttpStatus.OK);
                        });
    }

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter eventos() {

        return this.eventos.inscrever();
    }
}
