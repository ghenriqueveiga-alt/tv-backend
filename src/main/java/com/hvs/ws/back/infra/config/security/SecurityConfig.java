package com.hvs.ws.back.infra.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity,
            CorsConfigurationSource corsConfigurationSource) throws Exception {

        return httpSecurity
                // API stateless com Bearer JWT: CSRF nao se aplica (sem cookie de sessao)
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(registry -> registry
                .requestMatchers("/swagger-ui/**",
                        "/bus/v3/api-docs/**",
                        "/v3/api-docs/**",
                        "/tv-api-docs/**",
                        "/tv-documentation/**")
                        .permitAll())
                // O apelido do chat é por conta: a leitura e a escrita exigem
                // login e a identidade vem do JWT. Esta regra vem ANTES do GET
                // público de /chat/**, que senha liberaria o endpoint.
                .authorizeHttpRequests(registry -> registry
                .requestMatchers(HttpMethod.GET,
                        "/api/v1/chat/apelido",
                        "/api/v1/chat/status")
                .authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/v1/chat/apelido")
                .authenticated()
                // Presença: o heartbeat exige conta (quem é vem do JWT); a
                // listagem de conectados é só do admin e precisa vir ANTES do
                // GET público de /chat/**.
                .requestMatchers(HttpMethod.POST, "/api/v1/chat/presenca")
                .authenticated()
                .requestMatchers(HttpMethod.GET, "/api/v1/chat/presenca")
                .hasRole("admin")
                // Banimentos: a listagem é GET, então precisa vir ANTES do
                // GET público de /chat/**. Só admin lê e altera.
                .requestMatchers(HttpMethod.GET, "/api/v1/chat/banimentos")
                .hasRole("admin")
                .requestMatchers(HttpMethod.POST, "/api/v1/chat/banimentos")
                .hasRole("admin")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/chat/banimentos/**")
                .hasRole("admin")
                // Botão ao lado do nome na mensagem: somente admin resolve
                // o autor pelo id gravado no banco.
                .requestMatchers(HttpMethod.POST, "/api/v1/chat/mensagens/*/banir")
                .hasRole("admin")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/chat/mensagens/*/banir")
                .hasRole("admin")
                // Desfazer a exclusão de uma mensagem é ação de moderação.
                .requestMatchers(HttpMethod.POST, "/api/v1/chat/*/restaurar")
                .hasRole("admin")
                // Ver o texto original de uma apagada: só admin, antes do GET
                // público de /chat/**.
                .requestMatchers(HttpMethod.GET, "/api/v1/chat/*/original")
                .hasRole("admin"))
                .authorizeHttpRequests(registry -> registry
                .requestMatchers(HttpMethod.GET,
                        "/api/v1/propaganda",
                        "/api/v1/propaganda/**",
                        "/api/v1/anuncio",
                        "/api/v1/arquivo/**",
                        "/api/v1/grade/**",
                        "/api/v1/bloco/**",
                        "/api/v1/episodio/**",
                        "/api/v1/programa/**",
                        "/api/v1/canal/**",
                        "/api/v1/genero/**",
                        "/api/v1/linha-vermelha/**",
                        "/api/v1/chat",
                        "/api/v1/chat/**",
                        "/api/v1/player-quality",
                        "/api/v1/player-quality/**")
                        .permitAll())
                // o navegador emite HEAD antes do GET no <video>; sem isto o
                // probe caia em hasRole(admin) e voltava 401.
                .authorizeHttpRequests(registry -> registry
                .requestMatchers(HttpMethod.HEAD, "/api/v1/arquivo/**")
                        .permitAll())
                // submissao publica de anuncio (pagina anuncie)
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/anuncio")
                        .permitAll())
                // linha vermelha e sincronizada pelo player/grade sem login
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/linha-vermelha")
                        .permitAll())
                // chat: leitura e SSE sao publicos, mas ENVIAR exige conta logada
                // (qualquer usuario autenticado, nao precisa ser admin).
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/chat")
                        .authenticated())
                // apagar mensagem, limpar o chat todo e acao de moderador:
                // somente admin. O /api/v1/chat/todos tambem cai neste padrao.
                // (sem esta regra o DELETE cairia no /api/v1/** generico, que
                //  tambem exige admin — aqui fica explicito e documentado.)
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/chat/**")
                        .hasRole("admin"))
                // metricas de audiencia/propaganda: o player registra sem login
                // (quem assiste nao tem conta); os GET do painel continuam admin
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/metrica/**")
                        .permitAll())
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/linha-vermelha")
                        .permitAll())
                // Grade aberta: subir o video e cadastrar/editar/remover a
                // propaganda direto no modal, sem login de admin.
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/arquivo/upload")
                        .permitAll())
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/propaganda")
                        .permitAll())
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.POST, "/api/v1/propaganda/lote")
                        .permitAll())
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/propaganda/**")
                        .permitAll())
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/propaganda/**")
                        .permitAll())
                .authorizeHttpRequests(registry -> registry
                        .requestMatchers("/api/v1/**")
                        .hasRole("admin")
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(oauth2Configurer -> oauth2Configurer
                        .jwt(jwtConfigurer -> jwtConfigurer
                                .jwtAuthenticationConverter(jwt -> {
                                    // realm_access pode faltar (ex.: token de client_credentials)
                                    Map<String, Object> realmAccess = jwt.getClaim("realm_access");
                                    Collection<String> roles = realmAccess != null
                                            && realmAccess.get("roles") instanceof Collection<?> raw
                                            ? raw.stream().map(Object::toString).toList()
                                            : List.of();
                                    var grantedAuthorities = roles.stream()
                                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                                            .toList();
                                    return new JwtAuthenticationToken(jwt, grantedAuthorities);
                }))).build();
    }
}
