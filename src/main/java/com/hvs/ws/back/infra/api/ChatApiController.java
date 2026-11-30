package com.hvs.ws.back.infra.api;

import com.hvs.ws.back.app.command.chat.AlterarChatApelidoCommand;
import com.hvs.ws.back.app.command.chat.BanirChatUsuarioCommand;
import com.hvs.ws.back.app.command.chat.BanirChatUsuarioInput;
import com.hvs.ws.back.app.command.chat.BanirChatUsuarioPorMensagemCommand;
import com.hvs.ws.back.app.command.chat.CreateChatMensagemCommand;
import com.hvs.ws.back.app.command.chat.DesbanirChatUsuarioCommand;
import com.hvs.ws.back.app.command.chat.DesbanirChatUsuarioPorMensagemCommand;
import com.hvs.ws.back.app.command.chat.ReadChatApelidoCommand;
import com.hvs.ws.back.app.command.chat.ReadChatBanimentoStatusCommand;
import com.hvs.ws.back.app.command.chat.UpdateChatApelidoCommand;
import com.hvs.ws.back.app.output.chat.ChatBanimentoResultadoOutput;
import com.hvs.ws.back.app.output.chat.ReadChatMensagensOutput;
import com.hvs.ws.back.app.usecase.chat.BanirChatUsuarioPorMensagemUseCase;
import com.hvs.ws.back.app.usecase.chat.BanirChatUsuarioUseCase;
import com.hvs.ws.back.app.usecase.chat.ClearChatMensagensUseCase;
import com.hvs.ws.back.app.usecase.chat.CreateChatMensagemUseCase;
import com.hvs.ws.back.app.usecase.chat.DeleteChatMensagemUseCase;
import com.hvs.ws.back.app.usecase.chat.DesbanirChatUsuarioPorMensagemUseCase;
import com.hvs.ws.back.app.usecase.chat.DesbanirChatUsuarioUseCase;
import com.hvs.ws.back.app.usecase.chat.ReadAllChatBanimentosUseCase;
import com.hvs.ws.back.app.usecase.chat.ReadChatApelidoUseCase;
import com.hvs.ws.back.app.usecase.chat.ReadChatBanimentoStatusUseCase;
import com.hvs.ws.back.app.usecase.chat.ReadChatMensagensUseCase;
import com.hvs.ws.back.app.usecase.chat.UpdateChatApelidoUseCase;
import com.hvs.ws.back.domain.entity.chat.ChatMensagem;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatApiController {

    private final CreateChatMensagemUseCase createChatMensagemUseCase;
    private final ReadChatMensagensUseCase readChatMensagensUseCase;
    private final DeleteChatMensagemUseCase deleteChatMensagemUseCase;
    private final ClearChatMensagensUseCase clearChatMensagensUseCase;
    private final ReadChatApelidoUseCase readChatApelidoUseCase;
    private final UpdateChatApelidoUseCase updateChatApelidoUseCase;
    private final ReadChatBanimentoStatusUseCase readChatBanimentoStatusUseCase;
    private final ReadAllChatBanimentosUseCase readAllChatBanimentosUseCase;
    private final BanirChatUsuarioUseCase banirChatUsuarioUseCase;
    private final DesbanirChatUsuarioUseCase desbanirChatUsuarioUseCase;
    private final BanirChatUsuarioPorMensagemUseCase banirPorMensagemUseCase;
    private final DesbanirChatUsuarioPorMensagemUseCase desbanirPorMensagemUseCase;
    private final ChatEventHub eventos;

    public ChatApiController(final CreateChatMensagemUseCase createChatMensagemUseCase,
                             final ReadChatMensagensUseCase readChatMensagensUseCase,
                             final DeleteChatMensagemUseCase deleteChatMensagemUseCase,
                             final ClearChatMensagensUseCase clearChatMensagensUseCase,
                             final ReadChatApelidoUseCase readChatApelidoUseCase,
                             final UpdateChatApelidoUseCase updateChatApelidoUseCase,
                             final ReadChatBanimentoStatusUseCase readChatBanimentoStatusUseCase,
                             final ReadAllChatBanimentosUseCase readAllChatBanimentosUseCase,
                             final BanirChatUsuarioUseCase banirChatUsuarioUseCase,
                             final DesbanirChatUsuarioUseCase desbanirChatUsuarioUseCase,
                             final BanirChatUsuarioPorMensagemUseCase banirPorMensagemUseCase,
                             final DesbanirChatUsuarioPorMensagemUseCase desbanirPorMensagemUseCase,
                             final ChatEventHub eventos) {

        this.createChatMensagemUseCase = createChatMensagemUseCase;
        this.readChatMensagensUseCase = readChatMensagensUseCase;
        this.deleteChatMensagemUseCase = deleteChatMensagemUseCase;
        this.clearChatMensagensUseCase = clearChatMensagensUseCase;
        this.readChatApelidoUseCase = readChatApelidoUseCase;
        this.updateChatApelidoUseCase = updateChatApelidoUseCase;
        this.readChatBanimentoStatusUseCase = readChatBanimentoStatusUseCase;
        this.readAllChatBanimentosUseCase = readAllChatBanimentosUseCase;
        this.banirChatUsuarioUseCase = banirChatUsuarioUseCase;
        this.desbanirChatUsuarioUseCase = desbanirChatUsuarioUseCase;
        this.banirPorMensagemUseCase = banirPorMensagemUseCase;
        this.desbanirPorMensagemUseCase = desbanirPorMensagemUseCase;
        this.eventos = eventos;
    }

    /** Histórico: últimas mensagens, mais antiga primeiro. Público. */
    @GetMapping
    public ResponseEntity<?> historico(@RequestParam(required = false, defaultValue = "100") Integer limite) {

        return this.readChatMensagensUseCase.execute(limite)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Apelido escolhido pelo usuário; vazio quando ainda não foi personalizado. */
    @GetMapping("/apelido")
    public ResponseEntity<?> lerApelido(@AuthenticationPrincipal Jwt jwt) {

        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return new ResponseEntity<>(
                this.readChatApelidoUseCase.execute(new ReadChatApelidoCommand(jwt.getSubject())),
                HttpStatus.OK);
    }

    /**
     * Troca o nome usado no chat. A conta vem do `sub` do JWT; o corpo traz
     * somente `aApelido`, então ninguém consegue alterar o apelido de outrem.
     */
    @PutMapping("/apelido")
    public ResponseEntity<?> alterarApelido(@AuthenticationPrincipal Jwt jwt,
                                            @RequestBody AlterarChatApelidoCommand aInput) {

        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        final var comando = new UpdateChatApelidoCommand(
                jwt.getSubject(), aInput == null ? null : aInput.aApelido());

        return this.updateChatApelidoUseCase.execute(comando)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Estado do banimento da conta logada; usado para desabilitar o chat. */
    @GetMapping("/status")
    public ResponseEntity<?> status(@AuthenticationPrincipal Jwt jwt) {

        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return this.readChatBanimentoStatusUseCase
                .execute(new ReadChatBanimentoStatusCommand(jwt.getSubject()))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Lista de contas banidas (admin). Nomes vêm do Keycloak; uuid é o `sub`. */
    @GetMapping("/banimentos")
    public ResponseEntity<?> banimentos() {

        return this.readAllChatBanimentosUseCase.execute(null)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /** Banimento só do chat: a conta continua ativa no Keycloak. */
    @PostMapping("/banimentos")
    public ResponseEntity<?> banir(@AuthenticationPrincipal Jwt jwt,
                                   @RequestBody BanirChatUsuarioInput aInput) {

        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        final var comando = new BanirChatUsuarioCommand(
                aInput == null ? null : aInput.aUsuarioUuid(), jwt.getSubject());

        return this.banirChatUsuarioUseCase.execute(comando)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        this::publicarBanimento);
    }

    /** Desfaz o banimento; o SSE avisa todos os espectadores. */
    @DeleteMapping("/banimentos/{uuid}")
    public ResponseEntity<?> desbanir(@PathVariable("uuid") String aUuid) {

        return this.desbanirChatUsuarioUseCase.execute(new DesbanirChatUsuarioCommand(aUuid))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        this::publicarBanimento);
    }

    /** Banimento pelo botão ao lado do nome: o autor vem da mensagem, não do cliente. */
    @PostMapping("/mensagens/{id}/banir")
    public ResponseEntity<?> banirPorMensagem(@AuthenticationPrincipal Jwt jwt,
                                              @PathVariable("id") Long aId) {

        if (jwt == null) return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        return this.banirPorMensagemUseCase
                .execute(new BanirChatUsuarioPorMensagemCommand(aId, jwt.getSubject()))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        this::publicarBanimento);
    }

    /** Desbanimento pelo botão da mensagem (o texto apagado permanece). */
    @DeleteMapping("/mensagens/{id}/banir")
    public ResponseEntity<?> desbanirPorMensagem(@PathVariable("id") Long aId) {

        return this.desbanirPorMensagemUseCase
                .execute(new DesbanirChatUsuarioPorMensagemCommand(aId))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        this::publicarBanimento);
    }

    /**
     * Envio exige conta: o SecurityConfig só deixa passar com Bearer JWT, e o
     * apelido da mensagem vem do token — o `aApelido` do corpo é ignorado.
     */
    @PostMapping
    public ResponseEntity<?> enviar(@AuthenticationPrincipal Jwt jwt,
                                    @RequestBody CreateChatMensagemCommand aInput) {

        if (jwt == null) return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        final boolean autorAdmin = ehAdmin(jwt);
        final var comando = new CreateChatMensagemCommand(
                apelidoDaConta(jwt), aInput.aTexto(), jwt.getSubject(), autorAdmin);
        return this.createChatMensagemUseCase.execute(comando)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> {
                            this.eventos.publicar(success);
                            return new ResponseEntity<>(success, HttpStatus.OK);
                        });
    }

    /**
     * Moderação: o SecurityConfig libera DELETE só para role admin. A mensagem
     * não some — o texto é trocado pela frase padrão e o evento SSE avisa a
     * todos os espectadores (inclusive quem não tem conta).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> apagar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {

        if (jwt == null) return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        return this.deleteChatMensagemUseCase.execute(id)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> {
                            this.eventos.publicarAtualizacao(success);
                            return new ResponseEntity<>(success, HttpStatus.OK);
                        });
    }

    /** Limpeza total (admin): remove todas as mensagens e avisa todos os
     *  espectadores para esvaziarem a lista em tempo real. Rota estática
     *  `/todos` tem precedência sobre `/{id}` do Spring. */
    @DeleteMapping("/todos")
    public ResponseEntity<?> limparTodos(@AuthenticationPrincipal Jwt jwt) {

        if (jwt == null) return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);

        return this.clearChatMensagensUseCase.execute(null)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.BAD_REQUEST),
                        success -> {
                            this.eventos.publicarLimpeza(success);
                            return new ResponseEntity<>(success, HttpStatus.OK);
                        });
    }

    /** SSE: `mensagem` para nova, `mensagem-atualizada` para moderada,
     *  `mensagens-atualizadas` para apagamento em massa ao banir,
     *  `chat-limpo` para limpeza total, `chat-banimento` para ban/unban,
     *  `conectado` ao abrir. */
    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter eventos() {

        return this.eventos.inscrever();
    }

    /** Publica o estado do banimento e as mensagens já alteradas no banco. */
    private ResponseEntity<?> publicarBanimento(final ChatBanimentoResultadoOutput aResultado) {

        this.eventos.publicarBanimento();
        this.eventos.publicarMensagensAtualizadas(
                new ReadChatMensagensOutput(aResultado.aMensagens()));
        return new ResponseEntity<>(aResultado, HttpStatus.OK);
    }

    /** Apelido salvo pela conta, com fallback para os dados do token. */
    private String apelidoDaConta(final Jwt jwt) {

        final String sub = jwt.getSubject();
        if (sub != null && !sub.isBlank()) {
            final var salvo = this.readChatApelidoUseCase.execute(new ReadChatApelidoCommand(sub));
            if (salvo.aPersonalizado() && !salvo.aApelido().isBlank()) {
                return this.normalizar(salvo.aApelido());
            }
        }

        String apelido = this.claim(jwt, "name");
        if (apelido.isBlank()) apelido = this.claim(jwt, "preferred_username");
        if (apelido.isBlank()) apelido = this.claim(jwt, "email");

        return this.normalizar(apelido);
    }

    private String normalizar(final String aApelido) {

        final String apelido = aApelido.trim().replaceAll("\\s+", " ");
        return apelido.substring(0, Math.min(apelido.length(), ChatMensagem.APELIDO_MAX));
    }

    private String claim(final Jwt jwt, final String nome) {

        final Object valor = jwt.getClaim(nome);
        return valor == null ? "" : valor.toString();
    }

    /** Mesma leitura de `realm_access` usada pelo convertidor de autoridades. */
    private boolean ehAdmin(final Jwt jwt) {

        final Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
            return false;
        }
        return roles.stream().map(Object::toString).anyMatch("admin"::equals);
    }
}
