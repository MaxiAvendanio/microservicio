package com.patitas.adapter.in.web;

import com.patitas.domain.exception.MascotaNotFoundException;
import com.patitas.domain.exception.ServicioNoDisponibleException;
import com.patitas.domain.exception.TurnoNotFoundException;
import com.patitas.domain.exception.TurnoVeterinarioNotAvailableException;
import com.patitas.domain.exception.VeterinarioNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Traduce las excepciones del dominio a respuestas HTTP con ErrorResponse.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({TurnoNotFoundException.class, MascotaNotFoundException.class, VeterinarioNotFoundException.class})
    public ResponseEntity<ErrorResponse> noEncontrado(RuntimeException ex, HttpServletRequest request) {
        return armar(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(TurnoVeterinarioNotAvailableException.class)
    public ResponseEntity<ErrorResponse> conflicto(RuntimeException ex, HttpServletRequest request) {
        return armar(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    public ResponseEntity<ErrorResponse> servicioNoDisponible(RuntimeException ex, HttpServletRequest request) {
        return armar(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> datosInvalidos(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return armar(HttpStatus.BAD_REQUEST, mensaje, request);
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
