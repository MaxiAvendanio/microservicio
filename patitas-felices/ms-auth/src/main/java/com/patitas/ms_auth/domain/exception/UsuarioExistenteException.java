package com.patitas.ms_auth.domain.exception;

public class UsuarioExistenteException extends RuntimeException {
    public UsuarioExistenteException(String username) {
        super("El usuario '" + username + "' ya existe");
    }
}
