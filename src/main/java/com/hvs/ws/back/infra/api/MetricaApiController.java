package com.hvs.ws.back.infra.api;

import com.hvs.ws.back.app.command.metrica.*;
import com.hvs.ws.back.app.usecase.metrica.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Métricas de audiência e de propaganda.
 *
 * <p>Os POSTs são públicos: o player registra sem login (quem assiste não tem
 * conta). Os GETs caem no {@code hasRole("admin")} geral do SecurityConfig —
 * o painel é só para administradores.</p>
 */
@RestController
@RequestMapping("/api/v1/metrica")
public class MetricaApiController {

    private final RegistrarHeartbeatUseCase registrarHeartbeatUseCase;
    private final RegistrarPropagandaUseCase registrarPropagandaUseCase;
    private final ReadAudienciaUseCase readAudienciaUseCase;
    private final ReadRelatorioPropagandaUseCase readRelatorioPropagandaUseCase;

    public MetricaApiController(final RegistrarHeartbeatUseCase registrarHeartbeatUseCase,
                                final RegistrarPropagandaUseCase registrarPropagandaUseCase,
                                final ReadAudienciaUseCase readAudienciaUseCase,
                                final ReadRelatorioPropagandaUseCase readRelatorioPropagandaUseCase) {

        this.registrarHeartbeatUseCase = registrarHeartbeatUseCase;
        this.registrarPropagandaUseCase = registrarPropagandaUseCase;
        this.readAudienciaUseCase = readAudienciaUseCase;
        this.readRelatorioPropagandaUseCase = readRelatorioPropagandaUseCase;
    }

    /** Batimento do player: "continuo no ar, neste bloco e estado". */
    @PostMapping("/heartbeat")
    public ResponseEntity<?> registrarHeartbeat(@RequestBody RegistrarHeartbeatCommand aInput) {

        return this.registrarHeartbeatUseCase.execute(aInput)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.UNPROCESSABLE_ENTITY),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Evento de exibição de propaganda (início, quartil, conclusão). */
    @PostMapping("/propaganda")
    public ResponseEntity<?> registrarPropaganda(@RequestBody RegistrarPropagandaCommand aInput) {

        return this.registrarPropagandaUseCase.execute(aInput)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.UNPROCESSABLE_ENTITY),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Painel: quem está no ar agora + série da janela pedida (minutos). */
    @GetMapping("/audiencia")
    public ResponseEntity<?> readAudiencia(@RequestParam(required = false) Integer minutos) {

        return this.readAudienciaUseCase.execute(ReadAudienciaCommand.from(minutos))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.UNPROCESSABLE_ENTITY),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Relatório de propaganda do período (dias, padrão 30). */
    @GetMapping("/propaganda")
    public ResponseEntity<?> readRelatorioPropaganda(@RequestParam(required = false) Integer dias) {

        return this.readRelatorioPropagandaUseCase.execute(ReadRelatorioPropagandaCommand.from(dias))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.UNPROCESSABLE_ENTITY),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }
}
