package com.patitas.ms_auth.domain.exception;

public class EmailExistenteException extends RuntimeException {
    public EmailExistenteException(String email) {
        super("El correo '" + email + "' ya existe");
    }
}
