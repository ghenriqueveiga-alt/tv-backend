package com.hvs.ws.back.domain.entity.usuario;

import com.hvs.ws.back.domain.entity.Entity;
import com.hvs.ws.back.domain.validation.ValidationHandler;

import java.util.Objects;

public class Usuario extends Entity<UsuarioId> {

    private final UsuarioUuid uuid;
    private final UsuarioStatus status;
    private final String login;
    private final String senha;
    private final String nome;
    private final UsuarioRole role;

    private Usuario(final UsuarioId id,
                    final UsuarioUuid uuid,
                    final UsuarioStatus status,
                    final String login,
                    final String senha,
                    final String nome,
                    final UsuarioRole role) {

        super(id);
        this.uuid = uuid;
        this.status = status;
        this.login = login;
        this.senha = senha;
        this.nome = nome;
        this.role = role;
    }

    public static Usuario create(final String aLogin,
                                 final String aSenha,
                                 final String aNome,
                                 final String aRole) {

        return new Usuario(
                UsuarioId.from(-1L),
                UsuarioUuid.unique(),
                UsuarioStatus.ACTIVE,
                aLogin,
                aSenha,
                aNome,
                UsuarioRole.findByValue(aRole));
    }

    public static Usuario update(final Long aId,
                                 final String aUuid,
                                 final String aStatusCode,
                                 final String aLogin,
                                 final String aSenha,
                                 final String aNome,
                                 final String aRole) {

        return new Usuario(
                aId != null ? UsuarioId.from(aId) : null,
                aUuid != null ? UsuarioUuid.from(aUuid) : null,
                aStatusCode != null ? UsuarioStatus.findByCode(aStatusCode) : null,
                aLogin,
                aSenha,
                aNome,
                aRole != null ? UsuarioRole.findByValue(aRole) : null);
    }

    public static Usuario patch(final String aStatusCode,
                                final String aLogin,
                                final String aSenha,
                                final String aNome,
                                final String aRole,
                                final Usuario aUsuarioDB) {

        return new Usuario(
                aUsuarioDB.getId(),
                aUsuarioDB.getUuid(),
                aStatusCode != null ? UsuarioStatus.findByCode(aStatusCode) : aUsuarioDB.getStatus(),
                aLogin != null ? aLogin : aUsuarioDB.getLogin(),
                aSenha != null ? aSenha : aUsuarioDB.getSenha(),
                aNome != null ? aNome : aUsuarioDB.getNome(),
                aRole != null ? UsuarioRole.findByValue(aRole) : aUsuarioDB.getRole());
    }

    public static Usuario from(final Long aId,
                               final String aUuid,
                               final String aStatusDesc,
                               final String aLogin,
                               final String aSenha,
                               final String aNome,
                               final String aRole) {

        return new Usuario(
                aId != null ? UsuarioId.from(aId) : null,
                aUuid != null ? UsuarioUuid.from(aUuid) : null,
                aStatusDesc != null ? UsuarioStatus.findByDesc(aStatusDesc) : null,
                aLogin,
                aSenha,
                aNome,
                aRole != null ? UsuarioRole.findByValue(aRole) : null);
    }

    public static Usuario from(final Long aId) {

        return new Usuario(
                aId != null ? UsuarioId.from(aId) : null,
                null,
                null,
                null,
                null,
                null,
                null);
    }

    public static Usuario from(final String aUuid) {

        return new Usuario(
                null,
                aUuid != null ? UsuarioUuid.from(aUuid) : null,
                null,
                null,
                null,
                null,
                null);
    }

    @Override
    public void validate(ValidationHandler aHandler) {

        new UsuarioValidator(aHandler, this).validate();
    }

    public UsuarioUuid getUuid() { return uuid; }
    public UsuarioStatus getStatus() { return status; }
    public String getLogin() { return login; }
    public String getSenha() { return senha; }
    public String getNome() { return nome; }
    public UsuarioRole getRole() { return role; }

    @Override
    public boolean equals(Object o) {

        if (o == null || getClass() != o.getClass())
            return false;

        if (!super.equals(o))
            return false;

        Usuario usuario = (Usuario) o;

        return Objects.equals(uuid, usuario.uuid) &&
                status == usuario.status &&
                Objects.equals(login, usuario.login) &&
                Objects.equals(senha, usuario.senha) &&
                Objects.equals(nome, usuario.nome) &&
                role == usuario.role;
    }

    @Override
    public int hashCode() {

        return Objects.hash(
                super.hashCode(),
                uuid,
                status,
                login,
                senha,
                nome,
                role);
    }
}
