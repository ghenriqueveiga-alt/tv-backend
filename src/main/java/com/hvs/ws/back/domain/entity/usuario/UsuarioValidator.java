package com.hvs.ws.back.domain.entity.usuario;

import com.hvs.ws.back.domain.validation.ValidationHandler;
import com.hvs.ws.back.domain.validation.Validator;
import com.hvs.ws.back.domain.validation.notification.Erro;

public class UsuarioValidator extends Validator {

    private static final int MAX_LENGTH = 255;
    private static final int MIN_LENGTH_LOGIN = 3;
    private static final int MIN_LENGTH_SENHA = 4;
    private static final int MIN_LENGTH_NOME = 2;
    private final Usuario usuario;

    public UsuarioValidator(ValidationHandler aHandler, final Usuario usuario) {
        super(aHandler);
        this.usuario = usuario;
    }

    @Override
    public void validate() {
        validateLogin();
        validateSenha();
        validateNome();
        validateRole();
    }

    private void validateLogin() {
        final var login = this.usuario.getLogin();
        if (login == null) {
            this.validationHandler().append(new Erro("'login' cannot be null"));
        }
        if (login != null && login.isBlank()) {
            this.validationHandler().append(new Erro("'login' cannot be blank"));
        }
        if (login != null) {
            final int length = login.trim().length();
            if (length < MIN_LENGTH_LOGIN || length > 100) {
                this.validationHandler().append(new Erro("'login' must contain a minimum of " + MIN_LENGTH_LOGIN +
                        " characters and a maximum of 100 characters"));
            }
        }
    }

    private void validateSenha() {
        // senha null e permitido: o Keycloak nao expoe o hash (leituras/updates
        // sem troca de senha trazem null). Obrigatorio apenas na criacao, checado
        // no use case.
        final var senha = this.usuario.getSenha();
        if (senha != null && senha.isBlank()) {
            this.validationHandler().append(new Erro("'senha' cannot be blank"));
        }
        if (senha != null) {
            final int length = senha.trim().length();
            if (length < MIN_LENGTH_SENHA || length > MAX_LENGTH) {
                this.validationHandler().append(new Erro("'senha' must contain a minimum of " + MIN_LENGTH_SENHA +
                        " characters and a maximum of " + MAX_LENGTH + " characters"));
            }
        }
    }

    private void validateNome() {
        final var nome = this.usuario.getNome();
        if (nome == null) {
            this.validationHandler().append(new Erro("'nome' cannot be null"));
        }
        if (nome != null && nome.isBlank()) {
            this.validationHandler().append(new Erro("'nome' cannot be blank"));
        }
        if (nome != null) {
            final int length = nome.trim().length();
            if (length < MIN_LENGTH_NOME || length > MAX_LENGTH) {
                this.validationHandler().append(new Erro("'nome' must contain a minimum of " + MIN_LENGTH_NOME +
                        " characters and a maximum of " + MAX_LENGTH + " characters"));
            }
        }
    }

    private void validateRole() {
        if (this.usuario.getRole() == null) {
            this.validationHandler().append(new Erro("'role' must be 'admin' or 'user'"));
        }
    }
}
