package com.patitas.domain.port.in;

import com.patitas.domain.model.Turno;

import java.time.LocalDate;
import java.util.List;

public interface TurnoService {
    List<Turno> listarTodos();
    Turno buscarPorId(Long id);
    List<Turno> buscarPorVeterinarioIdYFecha(Long veterinarioId, LocalDate fecha);
    List<Turno> buscarPorVeterinarioId(Long veterinarioId);
    List<Turno> buscarPorMascotaId(Long mascotaId);
    Turno guardar(Turno turno);
    Turno cancelar(Long id);
    Turno actualizar(Long id, Turno datos);
}
