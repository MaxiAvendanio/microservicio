package com.patitas.domain.port.out;

import com.patitas.domain.model.Turno;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface TurnoRepositoryPort {
    List<Turno> buscarTodos();
    Turno buscarPorId(Long id);
    List<Turno> buscarPorVeterinarioId(Long veterinarioId);
    List<Turno> buscarPorMascotaId(Long mascotaId);
    Turno guardar(Turno turno);
    boolean estaDisponible(Long veterinarioId, LocalDateTime fecha);
    List<Turno> buscarPorVeterinarioIdYFecha(Long veterinarioId, LocalDateTime desde, LocalDateTime hasta);
}
