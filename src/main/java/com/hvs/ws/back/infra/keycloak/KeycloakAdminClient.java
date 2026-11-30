package com.hvs.ws.back.infra.keycloak;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Cliente minimo da Admin REST API do Keycloak (client_credentials com o
 * client tv-backend). Usado pelo gateway de usuarios para gerenciar contas
 * no Keycloak (fonte unica de verdade).
 */
@Component
public class KeycloakAdminClient {

    private final RestClient rest;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    private String accessToken;
    private Instant accessTokenExpiry = Instant.EPOCH;

    public KeycloakAdminClient(@Value("${keycloak.base-url}") final String aBaseUrl,
                               @Value("${keycloak.realm}") final String aRealm,
                               @Value("${keycloak.admin.client-id}") final String aClientId,
                               @Value("${keycloak.admin.client-secret}") final String aClientSecret) {

        this.rest = RestClient.builder().baseUrl(aBaseUrl).build();
        this.realm = aRealm;
        this.clientId = aClientId;
        this.clientSecret = aClientSecret;
    }

    public Optional<Map<String, Object>> findUserByLogin(final String aLogin) {

        final var users = this.rest.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/admin/realms/{realm}/users")
                        .queryParam("username", aLogin)
                        .queryParam("exact", "true")
                        .build(this.realm))
                .header("Authorization", "Bearer " + this.token())
                .retrieve()
                .body(List.class);

        return users != null && !users.isEmpty()
                ? Optional.of((Map<String, Object>) users.get(0))
                : Optional.empty();
    }

    public Optional<Map<String, Object>> findUserByUuid(final String aUuid) {

        try {
            final var user = this.rest.get()
                    .uri("/admin/realms/{realm}/users/{id}", this.realm, aUuid)
                    .header("Authorization", "Bearer " + this.token())
                    .retrieve()
                    .body(Map.class);

            return Optional.ofNullable(user);
        } catch (final Exception e) {
            return Optional.empty();
        }
    }

    public List<Map<String, Object>> listUsers(final int aFirst,
                                               final int aMax,
                                               final String aSearch) {

        final var users = this.rest.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/admin/realms/{realm}/users")
                            .queryParam("first", aFirst)
                            .queryParam("max", aMax);
                    if (aSearch != null && !aSearch.isBlank()) {
                        uriBuilder.queryParam("search", aSearch);
                    }
                    return uriBuilder.build(this.realm);
                })
                .header("Authorization", "Bearer " + this.token())
                .retrieve()
                .body(List.class);

        if (users == null) {
            return List.of();
        }

        return users.stream()
                .map(user -> (Map<String, Object>) user)
                .toList();
    }

    public long countUsers(final String aSearch) {

        final var spec = this.rest.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/admin/realms/{realm}/users")
                            .queryParam("first", 0)
                            .queryParam("max", 1);
                    if (aSearch != null && !aSearch.isBlank()) {
                        uriBuilder.queryParam("search", aSearch);
                    }
                    return uriBuilder.build(this.realm);
                })
                .header("Authorization", "Bearer " + this.token());

        final var response = spec.retrieve().toBodilessEntity();
        final var header = response.getHeaders().getFirst("X-Total-Count");

        return header != null ? Long.parseLong(header) : 0L;
    }

    public String createUser(final String aLogin,
                             final String aSenha,
                             final String aNome) {

        final Map<String, Object> payload = Map.of(
                "username", aLogin,
                "firstName", aNome != null ? aNome : aLogin,
                "enabled", true,
                "credentials", List.of(Map.of(
                        "type", "password",
                        "value", aSenha,
                        "temporary", false)));

        final var response = this.rest.post()
                .uri("/admin/realms/{realm}/users", this.realm)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + this.token())
                .body(payload)
                .retrieve()
                .toBodilessEntity();

        final var location = response.getHeaders().getLocation();
        if (location == null) {
            throw new IllegalStateException("Keycloak did not return a Location header for the created user.");
        }

        final var path = location.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }

    public void updateUser(final String aUuid,
                           final String aLogin,
                           final String aNome,
                           final boolean aEnabled) {

        final Map<String, Object> payload = Map.of(
                "id", aUuid,
                "username", aLogin,
                "firstName", aNome != null ? aNome : aLogin,
                "enabled", aEnabled);

        this.rest.put()
                .uri("/admin/realms/{realm}/users/{id}", this.realm, aUuid)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + this.token())
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    public void resetPassword(final String aUuid, final String aSenha) {

        final Map<String, Object> payload = Map.of(
                "type", "password",
                "value", aSenha,
                "temporary", false);

        this.rest.put()
                .uri("/admin/realms/{realm}/users/{id}/reset-password", this.realm, aUuid)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + this.token())
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteUser(final String aUuid) {

        this.rest.delete()
                .uri("/admin/realms/{realm}/users/{id}", this.realm, aUuid)
                .header("Authorization", "Bearer " + this.token())
                .retrieve()
                .toBodilessEntity();
    }

    public List<String> getRealmRoles(final String aUuid) {

        final var roles = this.rest.get()
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", this.realm, aUuid)
                .header("Authorization", "Bearer " + this.token())
                .retrieve()
                .body(List.class);

        if (roles == null) {
            return List.of();
        }

        return roles.stream()
                .map(role -> String.valueOf(((Map<?, ?>) role).get("name")))
                .toList();
    }

    public void addRealmRole(final String aUuid, final String aRoleName) {

        final var role = this.findRealmRole(aRoleName)
                .orElseThrow(() -> new IllegalStateException("Realm role '" + aRoleName + "' not found in Keycloak."));

        this.rest.post()
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", this.realm, aUuid)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + this.token())
                .body(List.of(role))
                .retrieve()
                .toBodilessEntity();
    }

    public void removeRealmRole(final String aUuid, final String aRoleName) {

        final var role = this.findRealmRole(aRoleName);
        if (role.isEmpty()) {
            return;
        }

        this.rest.method(org.springframework.http.HttpMethod.DELETE)
                .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", this.realm, aUuid)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + this.token())
                .body(List.of(role.get()))
                .retrieve()
                .toBodilessEntity();
    }

    private Optional<Map<String, Object>> findRealmRole(final String aRoleName) {

        final List<Map<String, Object>> roles = this.rest.get()
                .uri("/admin/realms/{realm}/roles", this.realm)
                .header("Authorization", "Bearer " + this.token())
                .retrieve()
                .body(List.class);

        if (roles == null) {
            return Optional.empty();
        }

        return roles.stream()
                .filter(role -> aRoleName.equals(role.get("name")))
                .findFirst();
    }

    private synchronized String token() {

        if (this.accessToken != null && Instant.now().isBefore(this.accessTokenExpiry.minusSeconds(30))) {
            return this.accessToken;
        }

        final var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", this.clientId);
        form.add("client_secret", this.clientSecret);

        final Map<String, Object> response = this.rest.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", this.realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("access_token") == null) {
            throw new IllegalStateException("Could not obtain an access token from Keycloak.");
        }

        this.accessToken = (String) response.get("access_token");
        final var expiresIn = response.get("expires_in") instanceof Number n ? n.longValue() : 60L;
        this.accessTokenExpiry = Instant.now().plusSeconds(expiresIn);

        return this.accessToken;
    }
}
