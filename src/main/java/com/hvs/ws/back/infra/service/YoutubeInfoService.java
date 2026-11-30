package com.hvs.ws.back.infra.service;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lê título e duração de um vídeo do YouTube para o modal de propaganda
 * preencher os campos sozinho quando o usuário cola a URL.
 *
 * Só extrai o ID do vídeo da URL do usuário e monta a URL de busca no servidor
 * (nunca faz fetch de URL arbitrária — evita SSRF). A watch page traz
 * og:title e lengthSeconds num único request; o oEmbed é o fallback do título.
 */
@Component
public class YoutubeInfoService {

    /** Título e duração (segundos) de um vídeo; duração null quando a página
     *  não entregou (ex.: live). */
    public record YoutubeInfo(String aTitulo, Integer aDuracaoSeg) {

    }

    private static final Pattern ID_WATCH = Pattern.compile(
            "(?:youtube\\.com/watch\\?(?:.*&)?v=|youtube\\.com/embed/|youtube\\.com/shorts/|youtube\\.com/live/|youtu\\.be/)([A-Za-z0-9_-]{11})");
    private static final Pattern OG_TITLE = Pattern.compile("<meta property=\"og:title\" content=\"([^\"]*)\"");
    private static final Pattern TAG_TITLE = Pattern.compile("<title>([^<]+)</title>");
    private static final Pattern LENGTH_SECONDS = Pattern.compile("\"lengthSeconds\":\"(\\d+)\"");
    private static final Pattern OEMBED_TITLE = Pattern.compile("\"title\":\"((?:[^\"\\\\]|\\\\.)*)\"");

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public Optional<YoutubeInfo> buscar(final String aUrl) {

        final String videoId = extrairId(aUrl);

        if (videoId == null) {
            return Optional.empty();
        }

        final String html = get("https://www.youtube.com/watch?v=" + videoId);

        if (html == null) {
            return Optional.empty();
        }

        String titulo = desescapeHtml(match(OG_TITLE, html));
        Integer duracao = null;

        final String segundos = match(LENGTH_SECONDS, html);
        if (segundos != null) {
            duracao = Integer.parseInt(segundos);
        }

        if (titulo == null) {
            titulo = match(TAG_TITLE, html);
            if (titulo != null && titulo.endsWith(" - YouTube")) {
                titulo = titulo.substring(0, titulo.length() - " - YouTube".length());
            }
        }

        if (titulo == null) {
            // watch page bloqueada/consent: oEmbed (endpoint público) ainda dá o título
            final String oembed = get("https://www.youtube.com/oembed?format=json&url="
                    + "https%3A%2F%2Fwww.youtube.com%2Fwatch%3Fv%3D" + videoId);
            if (oembed != null) {
                titulo = desescapeJson(match(OEMBED_TITLE, oembed));
            }
        }

        if (titulo == null || titulo.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(new YoutubeInfo(titulo.trim(), duracao));
    }

    /** watch?v=, /embed/, /shorts/, /live/, youtu.be/ → id (null se não for). */
    static String extrairId(final String aUrl) {

        if (aUrl == null || aUrl.isBlank()) {
            return null;
        }

        final Matcher matcher = ID_WATCH.matcher(aUrl.trim());

        return matcher.find() ? matcher.group(1) : null;
    }

    private String get(final String aUrl) {

        try {
            final var request = HttpRequest.newBuilder()
                    .uri(URI.create(aUrl))
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36")
                    .header("Accept-Language", "pt-BR,pt;q=0.9,en;q=0.8")
                    .timeout(Duration.ofSeconds(8))
                    .GET()
                    .build();

            final var response = this.http.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200 ? response.body() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static String match(final Pattern aPattern, final String aHtml) {

        if (aHtml == null) {
            return null;
        }

        final Matcher matcher = aPattern.matcher(aHtml);

        return matcher.find() ? matcher.group(1) : null;
    }

    private static String desescapeHtml(final String aValue) {

        if (aValue == null) {
            return null;
        }

        return aValue.replace("&amp;", "&")
                .replace("&#39;", "'")
                .replace("&quot;", "\"")
                .replace("&lt;", "<")
                .replace("&gt;", ">");
    }

    private static String desescapeJson(final String aValue) {

        if (aValue == null) {
            return null;
        }

        return aValue.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
