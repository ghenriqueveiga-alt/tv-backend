package com.hvs.ws.back.infra.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hvs.ws.back.app.command.arquivo.*;
import com.hvs.ws.back.app.usecase.arquivo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/arquivo")
public class ArquivoApiController {

    /** Extensões aceitas como vídeo de propaganda (a mesma lista do front). */
    private static final Set<String> VIDEO_EXTS =
            Set.of(".mp4", ".mkv", ".webm", ".mov", ".avi", ".flv",
                   ".mpg", ".mpeg", ".m4v", ".wmv", ".rmvb");

    private final CreateArquivoUseCase createArquivoUseCase;
    private final ReadArquivoUseCase readArquivoUseCase;
    private final ReadAllArquivoUseCase readAllArquivoUseCase;
    private final UpdateArquivoUseCase updateArquivoUseCase;
    private final PatchArquivoUseCase patchArquivoUseCase;
    private final DeleteArquivoUseCase deleteArquivoUseCase;

    /** Raiz das mídias (`webstore.media.root`); uploads caem em `propagandas/`. */
    private final String mediaRoot;

    /** Cache por caminho: o arquivo tem fluxo de áudio? (ffprobe; evita refazer a cada stall). */
    private final ConcurrentHashMap<String, Boolean> temAudioCache = new ConcurrentHashMap<>();

    public ArquivoApiController(final CreateArquivoUseCase createArquivoUseCase,
                                final ReadArquivoUseCase readArquivoUseCase,
                                final ReadAllArquivoUseCase readAllArquivoUseCase,
                                final UpdateArquivoUseCase updateArquivoUseCase,
                                final PatchArquivoUseCase patchArquivoUseCase,
                                final DeleteArquivoUseCase deleteArquivoUseCase,
                                @Value("${webstore.media.root:./media}") final String mediaRoot) {

        this.createArquivoUseCase = createArquivoUseCase;
        this.readArquivoUseCase = readArquivoUseCase;
        this.readAllArquivoUseCase = readAllArquivoUseCase;
        this.updateArquivoUseCase = updateArquivoUseCase;
        this.patchArquivoUseCase = patchArquivoUseCase;
        this.deleteArquivoUseCase = deleteArquivoUseCase;
        this.mediaRoot = mediaRoot;
    }

    @PostMapping
    public ResponseEntity<?> createArquivo(@RequestBody CreateArquivoCommand aInput) {

        return this.createArquivoUseCase.execute(aInput)
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /**
     * Envia o vídeo da propaganda: grava o arquivo em `{mediaRoot}/propagandas/`
     * e cria o registro do catálogo (nome original, extensão, tamanho, caminho).
     * Devolve o arquivo criado já com o id, para a propaganda associar.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadArquivo(@RequestParam("file") final MultipartFile aFile) {

        final String original = aFile.getOriginalFilename() != null ? aFile.getOriginalFilename().trim() : "";
        final String ext = extrairExtensao(original);

        if (aFile.isEmpty() || original.isEmpty()) {
            return new ResponseEntity<>("Arquivo vazio.", HttpStatus.BAD_REQUEST);
        }
        if (!VIDEO_EXTS.contains(ext)) {
            return new ResponseEntity<>("Formato de video nao suportado: " + ext, HttpStatus.BAD_REQUEST);
        }

        final Path pasta = Paths.get(this.mediaRoot, "propagandas");
        final Path destino = pasta.resolve(UUID.randomUUID() + ext).toAbsolutePath();

        try {
            Files.createDirectories(pasta);
            aFile.transferTo(destino.toFile());
        } catch (IOException e) {
            return new ResponseEntity<>("Falha ao gravar o arquivo: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        final String nome = original.length() > 200 ? original.substring(0, 200) : original;
        final String caminho = destino.toString().replace('\\', '/');

        return this.createArquivoUseCase
                .execute(new CreateArquivoCommand(nome, ext, aFile.getSize(), caminho))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> this.readArquivoUseCase.execute(ReadArquivoCommand.from(success.aId()))
                                .fold(readError -> new ResponseEntity<>(success, HttpStatus.OK),
                                        readOk -> new ResponseEntity<>(
                                                readOk.comDuracao(lerDuracaoFFprobe(destino)),
                                                HttpStatus.OK)));
    }

    /**
     * Duração do vídeo em segundos lida com o ffprobe logo após o upload (o
     * navegador não lê metadados de mkv/avi/etc.). Null quando o ffprobe não
     * está disponível ou não conseguiu ler — o front então mantém a leitura
     * local ou pede a duração manualmente.
     */
    private static Long lerDuracaoFFprobe(final Path aArquivo) {

        try {
            final Process processo = new ProcessBuilder(
                    "ffprobe", "-v", "error",
                    "-show_entries", "format=duration",
                    "-of", "default=noprint_wrappers=1:nokey=1",
                    aArquivo.toString()).start();

            if (!processo.waitFor(10, TimeUnit.SECONDS)) {
                processo.destroyForcibly();
                return null;
            }

            final String saida = new String(processo.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8).trim();
            if (processo.exitValue() != 0 || saida.isEmpty()) {
                return null;
            }

            final double segundos = Double.parseDouble(saida.split("\\R")[0].trim());
            return segundos > 0 ? Math.round(segundos) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** "meu_video.MP4" → ".mp4" (o catálogo guarda a extensão com o ponto). */
    private static String extrairExtensao(final String aNome) {
        final int ponto = aNome.lastIndexOf('.');
        return ponto < 0 ? "" : aNome.substring(ponto).toLowerCase();
    }

    @GetMapping(value = "/id/{id}")
    public ResponseEntity<?> readArquivoById(@PathVariable("id") Long aId) {

        return this.readArquivoUseCase.execute(ReadArquivoCommand.from(aId))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @GetMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> readArquivoByUuid(@PathVariable("uuid") String aUuid) {

        return this.readArquivoUseCase.execute(ReadArquivoCommand.from(aUuid))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @GetMapping
    public ResponseEntity<?> readAllArquivo(@RequestParam(required = false) String search,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(defaultValue = "id") String sort,
                                            @RequestParam(defaultValue = "asc") String direction) {

        return this.readAllArquivoUseCase.execute(new ReadAllArquivoCommand(
                        new ArquivoSearchQuery(search, page, size, sort, direction)))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PutMapping(value = "/id/{id}")
    public ResponseEntity<?> updateArticleById(@PathVariable("id") Long aId,
                                               @RequestBody UpdateArquivoCommand aInput) {

        return this.updateArquivoUseCase.execute(UpdateArquivoCommand.from(aId, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PutMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> updateArticleByUuid(@PathVariable("uuid") String aUuid,
                                                 @RequestBody UpdateArquivoCommand aInput) {

        return this.updateArquivoUseCase.execute(UpdateArquivoCommand.from(aUuid, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PatchMapping(value = "/id/{id}")
    public ResponseEntity<?> patchArquivoById(@PathVariable("id") Long aId,
                                              @RequestBody PatchArquivoCommand aInput) {

        return this.patchArquivoUseCase.execute(PatchArquivoCommand.from(aId, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @PatchMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> patchArquivoByUuid(@PathVariable("uuid") String aUuid,
                                                @RequestBody PatchArquivoCommand aInput) {

        return this.patchArquivoUseCase.execute(PatchArquivoCommand.from(aUuid, aInput))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @DeleteMapping(value = "/id/{id}")
    public ResponseEntity<?> deleteArquivoById(@PathVariable("id") Long aId) {

        return this.deleteArquivoUseCase.execute(DeleteArquivoCommand.from(aId))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    @DeleteMapping(value = "/uuid/{uuid}")
    public ResponseEntity<?> deleteArquivoByUuid(@PathVariable("uuid") String aUuid) {

        return this.deleteArquivoUseCase.execute(DeleteArquivoCommand.from(aUuid))
                .fold(error -> new ResponseEntity<>(error, HttpStatus.CONFLICT),
                        success -> new ResponseEntity<>(success, HttpStatus.OK));
    }

    /**
     * HEAD sem corpo: o navegador (Gecko/Chromium) emite um HEAD antes do
     * GET em algumas situações; delegar ao GET faria o stream completo só
     * para descartar o corpo (segundos de atraso). Aqui só os headers.
     */
    @RequestMapping(value = "/{id}/stream", method = RequestMethod.HEAD)
    public ResponseEntity<Void> headArquivo(@PathVariable("id") Long aId,
                                            @RequestParam(value = "altura", required = false) Integer aAltura,
                                            @RequestHeader(value = "Range", required = false) String aRange) {

        // Variante "baixa" (altura=N): mp4 fragmentado gerado sob demanda —
        // sem tamanho conhecido, entao HEAD responde so os headers.
        if (aAltura != null) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("video/mp4"))
                    .header(HttpHeaders.ACCEPT_RANGES, "none")
                    .build();
        }

        return this.readArquivoUseCase.execute(ReadArquivoCommand.from(aId))
                .fold(error -> ResponseEntity.notFound().<Void>build(),
                        output -> {
                            final File file = new File(output.aCaminho());
                            if (!file.exists()) {
                                return ResponseEntity.notFound().<Void>build();
                            }

                            final long fileLength = file.length();
                            final String contentType = resolveContentType(output.aTipo());
                            // range múltiplo (vírgula) não é atendido: ignoramos
                            // o Range e servimos o arquivo inteiro (200) — RFC 9110
                            // permite ignorar um Range não suportado.
                            final boolean full = aRange == null || aRange.contains(",");

                            if (full) {
                                return ResponseEntity.ok()
                                        .contentType(MediaType.parseMediaType(contentType))
                                        .contentLength(fileLength)
                                        .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                                        .build();
                            }

                            final long[] range = parseRange(aRange, fileLength);
                            if (range == null) {
                                return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                                        .header(HttpHeaders.CONTENT_RANGE, "bytes */" + fileLength)
                                        .build();
                            }

                            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                                    .contentType(MediaType.parseMediaType(contentType))
                                    .header(HttpHeaders.CONTENT_RANGE,
                                            "bytes " + range[0] + "-" + range[1] + "/" + fileLength)
                                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                                    .contentLength(range[1] - range[0] + 1)
                                    .build();
                        });
    }

    @GetMapping(value = "/{id}/stream")
    public ResponseEntity<StreamingResponseBody> streamArquivo(@PathVariable("id") Long aId,
                                                               @RequestParam(value = "altura", required = false) Integer aAltura,
                                                               @RequestParam(value = "inicio", required = false) Double aInicio,
                                                               @RequestParam(value = "bitrate", required = false) Integer aBitrate,
                                                               @RequestHeader(value = "Range", required = false) String aRange) {

        return this.readArquivoUseCase.execute(ReadArquivoCommand.from(aId))
                .fold(error -> ResponseEntity.notFound().<StreamingResponseBody>build(),
                        output -> {
                            final String resolved = output.aCaminho();
                            final File file = new File(resolved);

                            if (!file.exists()) {
                                return ResponseEntity.notFound().<StreamingResponseBody>build();
                            }

                            // Variante "baixa": transcodifica 360p no momento (ffmpeg
                            // -> mp4 fragmentado no pipe). Usada pelo player quando a
                            // rede/decode nao aguenta o bitrate original. O timestamp
                            // e' preservado (setpts) para bater com a grade e as legendas.
                            if (aAltura != null) {
                                return streamTranscodificado(file, aAltura, aInicio, aBitrate);
                            }

                            final String contentType = resolveContentType(output.aTipo());
                            final long fileLength = file.length();
                            // range múltiplo (vírgula): ignorar e servir completo
                            final boolean full = aRange == null || aRange.contains(",");

                            final long[] range = full ? null : parseRange(aRange, fileLength);

                            if (full) {
                                // Buffers grandes + saída bufferizada: menos idas
                                // ao sistema de arquivos/flip por escrita, fluxo
                                // mais estável em rede lenta (.onion/celular).
                                final StreamingResponseBody stream = outputStream -> {
                                    try (var in = new BufferedInputStream(new FileInputStream(file), 131072)) {
                                        final var out = new BufferedOutputStream(outputStream, 65536);
                                        in.transferTo(out);
                                        out.flush();
                                    }
                                };
                                return ResponseEntity.ok()
                                        .contentType(MediaType.parseMediaType(contentType))
                                        .contentLength(fileLength)
                                        .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                                        .body(stream);
                            }

                            if (range == null) {
                                // Range malformado/insatisfatório: 416 com o
                                // tamanho total (RFC 9110 §14.4) em vez de 500 —
                                // 500 vira "formato de vídeo não suportado" no
                                // navegador.
                                final HttpHeaders range416 = new HttpHeaders();
                                range416.set(HttpHeaders.CONTENT_RANGE, "bytes */" + fileLength);
                                return new ResponseEntity<>(null, range416,
                                        HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE);
                            }

                            final long start = range[0];
                            final long end = range[1];
                            final long contentLength = end - start + 1;

                            final StreamingResponseBody stream = outputStream -> {
                                try (var in = new BufferedInputStream(new FileInputStream(file), 131072)) {
                                    in.skip(start);
                                    final var out = new BufferedOutputStream(outputStream, 65536);
                                    final byte[] buffer = new byte[65536];
                                    long remaining = contentLength;
                                    int read;
                                    while (remaining > 0 && (read = in.read(buffer, 0, (int) Math.min(buffer.length, remaining))) != -1) {
                                        out.write(buffer, 0, read);
                                        remaining -= read;
                                    }
                                    out.flush();
                                }
                            };

                            final HttpHeaders headers = new HttpHeaders();
                            headers.setContentType(MediaType.parseMediaType(contentType));
                            headers.set(HttpHeaders.CONTENT_RANGE,
                                    "bytes " + start + "-" + end + "/" + fileLength);
                            headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");
                            headers.setContentLength(contentLength);

                            return new ResponseEntity<>(stream, headers, HttpStatus.PARTIAL_CONTENT);
                        });
    }

    /**
     * Legenda em português convertida para WebVTT, para o {@code <track>} do
     * player. O navegador não expõe faixas embutidas de MKV (a maioria do
     * catálogo), então extraímos a faixa por ffmpeg e servimos pronta; fica
     * em cache em {@code /tmp/arquivo-legendas/}.404 = não há legenda no
     * idioma pedido — o player simplesmente segue sem legenda.
     */
    @GetMapping(value = "/{id}/legenda/{lang}")
    public ResponseEntity<byte[]> legendaArquivo(@PathVariable("id") final Long aId,
                                                 @PathVariable("lang") final String aLang) {

        return this.readArquivoUseCase.execute(ReadArquivoCommand.from(aId))
                .fold(error -> ResponseEntity.notFound().build(),
                        output -> {
                            final File file = new File(output.aCaminho());
                            if (!file.isFile() || file.length() == 0) {
                                return ResponseEntity.notFound().build();
                            }

                            final String idioma = aLang == null ? "pt" : aLang.trim().toLowerCase(Locale.ROOT);
                            if (!Set.of("pt", "por", "pt-br", "pb").contains(idioma)) {
                                return ResponseEntity.notFound().build();
                            }

                            final Path cache = Paths.get("/tmp/arquivo-legendas", aId + ".pt.vtt");
                            try {
                                if (!Files.isRegularFile(cache) || Files.size(cache) == 0) {
                                    final int streamIdx = escolherFaixaPortugues(file);
                                    if (streamIdx < 0) {
                                        return ResponseEntity.notFound().build();
                                    }

                                    Files.createDirectories(cache.getParent());
                                    final Path parcial = Paths.get(cache + ".parcial");
                                    Files.deleteIfExists(parcial);
                                    final boolean ok = executar(List.of(
                                            "ffmpeg", "-y", "-v", "error",
                                            "-i", file.getAbsolutePath(),
                                            "-map", "0:" + streamIdx,
                                            "-c:s", "webvtt", "-f", "webvtt",
                                            parcial.toString()));
                                    if (!ok || !Files.isRegularFile(parcial) || Files.size(parcial) == 0) {
                                        Files.deleteIfExists(parcial);
                                        return ResponseEntity.notFound().build();
                                    }
                                    try {
                                        Files.move(parcial, cache,
                                                StandardCopyOption.ATOMIC_MOVE,
                                                StandardCopyOption.REPLACE_EXISTING);
                                    } catch (final AtomicMoveNotSupportedException e) {
                                        Files.move(parcial, cache, StandardCopyOption.REPLACE_EXISTING);
                                    }
                                }

                                final byte[] vtt = Files.readAllBytes(cache);
                                return ResponseEntity.ok()
                                        .contentType(new MediaType("text", "vtt", StandardCharsets.UTF_8))
                                        .contentLength(vtt.length)
                                        .body(vtt);
                            } catch (final Exception e) {
                                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .build();
                            }
                        });
    }

    /**
     * Escolhe a faixa de legenda: prefere tag de português (por/pt/pt-br/pb);
     * se não houver nenhuma e o arquivo tiver UMA única faixa sem idioma,
     * usa essa (releases antigos sem tag). Devolve o índice da faixa ou -1.
     */
    private int escolherFaixaPortugues(final File aFile) {
        try {
            final Process processo = new ProcessBuilder(
                    "ffprobe", "-v", "error",
                    "-select_streams", "s",
                    "-show_entries", "stream=index:stream_tags=language",
                    "-of", "json",
                    aFile.getAbsolutePath())
                    .redirectErrorStream(true)
                    .start();
            final String json = new String(processo.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!processo.waitFor(30, TimeUnit.SECONDS)) {
                processo.destroyForcibly();
                return -1;
            }
            if (processo.exitValue() != 0) {
                return -1;
            }

            final JsonNode faixas = new ObjectMapper().readTree(json).path("streams");
            if (!faixas.isArray() || faixas.isEmpty()) {
                return -1;
            }

            int semIdioma = -1;
            for (final JsonNode faixa : faixas) {
                final int idx = faixa.path("index").asInt(-1);
                if (idx < 0) {
                    continue;
                }
                final String lang = faixa.path("tags").path("language").asText("").trim().toLowerCase(Locale.ROOT);
                if (Set.of("por", "pt", "pt-br", "pb", "pt-pt").contains(lang)) {
                    return idx;
                }
                if (lang.isEmpty() && semIdioma < 0) {
                    semIdioma = idx;
                }
            }
            return faixas.size() == 1 && semIdioma >= 0 ? semIdioma : -1;
        } catch (final Exception e) {
            return -1;
        }
    }

    /** Roda um comando (ffmpeg) esvaziando a saída antes de aguardar (sem deadlock). */
    private boolean executar(final List<String> aComando) {
        try {
            final Process processo = new ProcessBuilder(aComando)
                    .redirectErrorStream(true)
                    .start();
            processo.getInputStream().readAllBytes();
            if (!processo.waitFor(90, TimeUnit.SECONDS)) {
                processo.destroyForcibly();
                return false;
            }
            return processo.exitValue() == 0;
        } catch (final Exception e) {
            return false;
        }
    }

    /**
     * Stream de "qualidade baixa": ffmpeg transcodifica para H.264 360p
     * (mp4 fragmentado) direto no pipe — sem gravar em disco (F: esta cheio).
     * `inicio` entra como -ss (seek rapido) e o setpts devolve o offset na
     * linha do tempo original, para o player continuar sincronizado com a
     * grade e as legendas. Range nao se aplica: o navegador baixa em ordem.
     */
    private ResponseEntity<StreamingResponseBody> streamTranscodificado(final File aFile,
                                                                       final int aAltura,
                                                                       final Double aInicio,
                                                                       final Integer aBitrate) {

        final int altura = Math.max(144, Math.min(aAltura, 720));
        // Bitrate alvo (kbps). Default 800; o cliente pode pedir menos (ex.: Tor,
        // ~200kbps disponiveis) para o stream caber na banda real.
        final int bitrate = (aBitrate == null || aBitrate <= 0)
                ? 800 : Math.max(120, Math.min(aBitrate, 4000));
        final int audioBitrate = Math.max(32, Math.min(96, bitrate / 8));
        final long inicio = (aInicio == null || aInicio.isNaN() || aInicio < 0)
                ? 0L : (long) Math.floor(aInicio);
        final String caminho = aFile.getAbsolutePath();
        final boolean temAudio = this.temAudioCache.computeIfAbsent(caminho, this::probeTemAudio);

        final List<String> cmd = new ArrayList<>(List.of(
                "ffmpeg", "-nostdin", "-hide_banner", "-loglevel", "error",
                // Fontes do catalogo as vezes tem trechos corrompidos/truncados.
                // Sem isso o ffmpeg aborta no meio do pipe e o mp4 fragmentado
                // chega incompleto ao navegador, que dispara MEDIA_ERR_DECODE
                // (o "aparelho nao conseguiu decodificar o video"). Com
                // discardcorrupt/ignore_err ele pula o pacote ruim e segue.
                "-fflags", "+discardcorrupt", "-err_detect", "ignore_err",
                "-ss", String.valueOf(inicio), "-i", caminho,
                "-map", "0:v:0", "-map", "0:a:0?",
                // min(altura,ih): nao amplia fontes ja pequenas; setpts devolve
                // o offset da linha do tempo original (grade/legendas continuam).
                "-vf", "scale=-2:min(" + altura + "\\,ih),setpts=PTS-STARTPTS+" + inicio + "/TB"));
        if (temAudio) {
            cmd.addAll(List.of("-af", "asetpts=PTS-STARTPTS+" + inicio + "/TB"));
        }
        cmd.addAll(List.of(
                // maxrate: variante SEMPRE menor que a fonte (sem ele, crf 25
                // ultrafast pode gerar arquivo maior que um original ja podre
                // de bitrate — ai a "qualidade baixa" pioraria o stream).
                "-c:v", "libx264", "-preset", "ultrafast", "-crf", "25",
                "-maxrate", bitrate + "k", "-bufsize", (bitrate * 2) + "k",
                "-g", "48", "-pix_fmt", "yuv420p",
                "-c:a", "aac", "-b:a", audioBitrate + "k",
                "-movflags", "frag_keyframe+empty_moov+default_base_moof",
                "-f", "mp4", "pipe:1"));

        final StreamingResponseBody stream = outputStream -> {
            Process proc = null;
            try {
                proc = new ProcessBuilder(cmd).start();
                final Process atual = proc;
                // stderr em thread propria: se o pipe encher, o ffmpeg trava.
                final Thread dreno = new Thread(() -> {
                    try (InputStream err = atual.getErrorStream()) {
                        err.readAllBytes();
                    } catch (IOException ignored) { }
                }, "ffmpeg-stderr");
                dreno.setDaemon(true);
                dreno.start();
                try (InputStream in = atual.getInputStream()) {
                    // Buffer grande: transferTo usaria 8KB (muitas escritas
                    // miudas p/ o nginx/Tor). 128KB reduz chamadas de write.
                    final byte[] buf = new byte[131072];
                    int n;
                    while ((n = in.read(buf)) != -1) {
                        outputStream.write(buf, 0, n);
                    }
                    outputStream.flush();
                }
            } catch (Exception ignored) {
                // Cliente desconectou ou ffmpeg falhou: o navegador ve o stream
                // truncado e dispara o "error" do <video> (recuperacao do player).
            } finally {
                if (proc != null) {
                    proc.destroyForcibly();
                }
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("video/mp4"))
                // nginx: entrega pedaco a pedaco (o location de video bufferiza).
                .header("X-Accel-Buffering", "no")
                .header(HttpHeaders.ACCEPT_RANGES, "none")
                .body(stream);
    }

    /** Tem fluxo de audio? (ffprobe; false quando nao da pra ler). */
    private boolean probeTemAudio(final String aCaminho) {
        try {
            final Process processo = new ProcessBuilder(
                    "ffprobe", "-v", "error", "-select_streams", "a:0",
                    "-show_entries", "stream=codec_type", "-of", "csv=p=0",
                    aCaminho).start();
            if (!processo.waitFor(10, TimeUnit.SECONDS)) {
                processo.destroyForcibly();
                return false;
            }
            final String saida = new String(processo.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8).trim();
            return processo.exitValue() == 0 && !saida.isEmpty();
        } catch (final Exception e) {
            return false;
        }
    }

    /**
     * Interpreta um cabeçalho Range de arquivo único.
     * Suporta "bytes=N-M", "bytes=N-" e o sufixo "bytes=-N" (o Gecko/Chromium
     * usa o sufixo para sondar o fim do arquivo e localizar o átomo `moov`
     * quando o MP4 não é faststart). Devolve {@code null} quando o valor é
     * malformado ou não satisfazível — o chamador responde 416 em vez de 500.
     */
    private long[] parseRange(final String aRange, final long aFileLength) {
        if (aFileLength <= 0) {
            return null;
        }

        final String rangeValue = aRange.trim().replace("bytes=", "").trim();
        final String[] parts = rangeValue.split("-", 2);

        if (parts.length != 2) {
            return null;
        }

        long start;
        long end;

        if (parts[0].isEmpty()) {
            // sufixo: últimos N bytes
            try {
                final long suffix = Long.parseLong(parts[1]);
                if (suffix <= 0) {
                    return null;
                }
                start = Math.max(0, aFileLength - suffix);
            } catch (NumberFormatException e) {
                return null;
            }
            end = aFileLength - 1;
        } else {
            try {
                start = Long.parseLong(parts[0]);
                end = parts[1].isEmpty() ? aFileLength - 1 : Long.parseLong(parts[1]);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        if (start < 0 || start >= aFileLength || start > end) {
            return null;
        }
        if (end >= aFileLength) {
            end = aFileLength - 1;
        }

        return new long[]{start, end};
    }

    private static String resolveContentType(final String aTipo) {
        if (aTipo == null || aTipo.isBlank()) {
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        // o catálogo guarda a extensão com ponto (".mp4"); sem tirar, viraria "video/.mp4"
        final String lower = aTipo.toLowerCase().trim();
        final String ext = lower.startsWith(".") ? lower.substring(1) : lower;
        return switch (ext) {
            case "mp4", "m4v" -> "video/mp4";
            case "avi" -> "video/x-msvideo";
            case "mkv" -> "video/x-matroska";
            case "flv" -> "video/x-flv";
            case "rmvb" -> "application/vnd.rn-realmedia-vbr";
            case "mov" -> "video/quicktime";
            case "wmv" -> "video/x-ms-wmv";
            case "webm" -> "video/webm";
            case "mpg", "mpeg" -> "video/mpeg";
            default -> ext.contains("/") ? ext : "video/" + ext;
        };
    }
}
