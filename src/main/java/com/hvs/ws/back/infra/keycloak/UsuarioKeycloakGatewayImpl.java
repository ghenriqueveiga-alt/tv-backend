package com.hvs.ws.back.infra.keycloak;

import com.hvs.ws.back.app.command.usuario.UsuarioSearchQuery;
import com.hvs.ws.back.domain.entity.usuario.Usuario;
import com.hvs.ws.back.domain.entity.usuario.UsuarioDomainGateway;
import com.hvs.ws.back.domain.entity.usuario.UsuarioId;
import com.hvs.ws.back.domain.entity.usuario.UsuarioRole;
import com.hvs.ws.back.domain.entity.usuario.UsuarioUuid;
import com.hvs.ws.back.domain.pagination.Pagination;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Gateway de usuarios apoiado no Keycloak (fonte unica de verdade).
 * O id Long do dominio nao existe no KC: usado -1 como placeholder; o
 * identificador real e o uuid (= id do usuario no KC).
 */
@Component
public class UsuarioKeycloakGatewayImpl implements UsuarioDomainGateway {

    private static final String ROLE_ADMIN = "admin";
    private static final String ROLE_USER = "user";

    private final KeycloakAdminClient client;

    public UsuarioKeycloakGatewayImpl(final KeycloakAdminClient aClient) {
        this.client = aClient;
    }

    @Override
    public Usuario create(final Usuario aUsuario) {

        final var uuid = this.client.createUser(aUsuario.getLogin(),
                                                aUsuario.getSenha(),
                                                aUsuario.getNome());

        final var roleName = aUsuario.getRole() != null ? aUsuario.getRole().getValue() : ROLE_USER;
        this.client.addRealmRole(uuid, roleName);

        return this.readByUuid(UsuarioUuid.from(uuid)).orElseThrow();
    }

    @Override
    public Optional<Usuario> read(final UsuarioId aId) {
        // o KC nao tem id numerico; identificacao e pelo uuid
        return Optional.empty();
    }

    @Override
    public Optional<Usuario> readByUuid(final UsuarioUuid aUuid) {

        return this.client.findUserByUuid(aUuid.getValue())
                .map(this::toDomain);
    }

    @Override
    public Optional<Usuario> readByLogin(final String aLogin) {

        return this.client.findUserByLogin(aLogin)
                .map(this::toDomain);
    }

    @Override
    public Pagination<Usuario> readAll(final UsuarioSearchQuery aQuery) {

        final var first = aQuery.page() * aQuery.size();
        final var total = this.client.countUsers(aQuery.search());
        final var totalPages = aQuery.size() > 0
                ? (total + aQuery.size() - 1) / aQuery.size()
                : 0L;

        final List<Usuario> content = this.client.listUsers(first, aQuery.size(), aQuery.search())
                .stream()
                .map(this::toDomain)
                .toList();

        return new Pagination<>(aQuery.page(), total, totalPages, content);
    }

    @Override
    public Usuario update(final Usuario aUsuario) {
        return this.save(aUsuario);
    }

    @Override
    public Usuario patch(final Usuario aUsuario) {
        return this.save(aUsuario);
    }

    @Override
    public void delete(final Usuario aUsuario) {
        // delete real no KC: o login fica livre automaticamente
        this.client.deleteUser(aUsuario.getUuid().getValue());
    }

    private Usuario save(final Usuario aUsuario) {

        final var uuid = aUsuario.getUuid().getValue();
        final var enabled = aUsuario.getStatus() != null
                && "AT".equals(aUsuario.getStatus().getCode());

        this.client.updateUser(uuid,
                               aUsuario.getLogin(),
                               aUsuario.getNome(),
                               enabled);

        if (aUsuario.getSenha() != null && !aUsuario.getSenha().isBlank()) {
            this.client.resetPassword(uuid, aUsuario.getSenha());
        }

        if (aUsuario.getRole() != null) {
            this.syncRole(uuid, aUsuario.getRole().getValue());
        }

        return this.readByUuid(aUsuario.getUuid()).orElseThrow();
    }

    private void syncRole(final String aUuid, final String aDesiredRole) {

        final var currentRoles = new ArrayList<>(this.client.getRealmRoles(aUuid));

        for (final var role : currentRoles) {
            if ((ROLE_ADMIN.equals(role) || ROLE_USER.equals(role)) && !role.equals(aDesiredRole)) {
                this.client.removeRealmRole(aUuid, role);
            }
        }

        if (!currentRoles.contains(aDesiredRole)) {
            this.client.addRealmRole(aUuid, aDesiredRole);
        }
    }

    private Usuario toDomain(final Map<String, Object> aUser) {

        final var uuid = String.valueOf(aUser.get("id"));
        final var login = String.valueOf(aUser.get("username"));
        final var nome = aUser.get("firstName") != null
                ? String.valueOf(aUser.get("firstName"))
                : login;
        final var enabled = Boolean.TRUE.equals(aUser.get("enabled"));
        final var roles = this.client.getRealmRoles(uuid);
        final var role = roles.contains(ROLE_ADMIN) ? ROLE_ADMIN : ROLE_USER;

        return Usuario.from(-1L,
                            uuid,
                            enabled ? "Active" : "Inactive",
                            login,
                            null,
                            nome,
                            role);
    }
}
