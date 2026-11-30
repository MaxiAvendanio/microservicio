package com.patitas.adapter.out.feign;

import com.patitas.domain.exception.ServicioNoDisponibleException;
import com.patitas.domain.port.out.VeterinarioServicePort;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Adaptador de SALIDA: implementa VeterinarioServicePort usando el cliente Feign.
 * Convierte el 404 remoto en false; cualquier otro fallo (servicio caido, timeout)
 * lo atrapa el circuit breaker y termina en ServicioNoDisponibleException.
 */
@Component
@RequiredArgsConstructor
public class VeterinarioFeignAdapter implements VeterinarioServicePort {

    private final VeterinarioFeignClient client;

    @Override
    @CircuitBreaker(name = "ms-veterinario", fallbackMethod = "existePorIdFallback")
    public boolean existePorId(Long id) {
        try {
            client.buscarPorId(id);
            return true;
        } catch (FeignException.NotFound e) {
            return false;
        }
    }

    public boolean existePorIdFallback(Long id, Throwable causa) {
        throw new ServicioNoDisponibleException("ms-veterinario");
    }
}
