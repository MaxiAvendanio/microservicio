package com.patitas.ms_auth.adapter.in.web;

import com.patitas.ms_auth.domain.exception.CredencialesInvalidasException;
import com.patitas.ms_auth.domain.exception.EmailExistenteException;
import com.patitas.ms_auth.domain.exception.UsuarioExistenteException;
import com.patitas.ms_auth.domain.exception.UsuarioNoAutorizadoException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> HandlerCredenciales(CredencialesInvalidasException ex, HttpServletRequest request){
        return armar(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    @ExceptionHandler(UsuarioExistenteException.class)
    public ResponseEntity<ErrorResponse> HandlerUsuarioExistente(UsuarioExistenteException ex, HttpServletRequest request){
        return armar(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(EmailExistenteException.class)
    public ResponseEntity<ErrorResponse> HandlerUsuarioExistente(EmailExistenteException ex, HttpServletRequest request){
        return armar(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(UsuarioNoAutorizadoException.class)
    public ResponseEntity<ErrorResponse> HandlerUsuarioNoAutorizado(UsuarioNoAutorizadoException ex, HttpServletRequest request){
        return armar(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    private ResponseEntity<ErrorResponse> armar(HttpStatus status, String mensaje, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI());
        return ResponseEntity.status(status).body(error);
    }
}
