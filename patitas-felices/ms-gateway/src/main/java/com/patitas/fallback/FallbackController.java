package com.patitas.fallback;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Cuando el circuit breaker de una ruta corta (servicio caido, lento o fallando seguido),
 * el Gateway reenvia el pedido aca y se responde 503 con un mensaje claro.
 */
@RestController
public class FallbackController {

    @RequestMapping("/fallback/{servicio}")
    public ResponseEntity<Map<String, Object>> servicioNoDisponible(@PathVariable String servicio) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", 503,
                "error", "Service Unavailable",
                "mensaje", "El servicio " + servicio + " no esta disponible en este momento. Intenta nuevamente en unos minutos."
        ));
    }
}