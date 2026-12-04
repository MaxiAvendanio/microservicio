package com.patitas.ms_auth.domain.exception;

public class UsuarioNoAutorizadoException extends RuntimeException {
    public UsuarioNoAutorizadoException(String username) {
        super ("El usuario '" + username + "' no puede acceder a esta ubicación");
    }
}
