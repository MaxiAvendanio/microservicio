package com.patitas.adapter.out.persistance;

import com.patitas.domain.model.EstadoTurno;
import com.patitas.domain.model.Turno;
import com.patitas.domain.port.out.TurnoRepositoryPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Long>, TurnoRepositoryPort {

    // Consultas que genera Spring Data (los nombres tienen que seguir su convencion)
    List<Turno> findByVeterinarioId(Long veterinarioId);
    List<Turno> findByMascotaId(Long mascotaId);
    List<Turno> findByVeterinarioIdAndFechaBetweenOrderByFechaAsc(Long veterinarioId, LocalDateTime desde, LocalDateTime hasta);
    boolean existsByVeterinarioIdAndFechaAndEstadoNot(Long veterinarioId, LocalDateTime fecha, EstadoTurno estado);

    // Implementacion del puerto
    @Override
    default List<Turno> buscarTodos() {
        return findAll();
    }

    @Override
    default Turno buscarPorId(Long id) {
        return findById(id).orElse(null);
    }

    @Override
    default List<Turno> buscarPorVeterinarioId(Long veterinarioId) {
        return findByVeterinarioId(veterinarioId);
    }

    @Override
    default List<Turno> buscarPorMascotaId(Long mascotaId) {
        return findByMascotaId(mascotaId);
    }

    @Override
    default Turno guardar(Turno turno) {
        return save(turno);
    }

    @Override
    default boolean estaDisponible(Long veterinarioId, LocalDateTime fecha) {
        return !existsByVeterinarioIdAndFechaAndEstadoNot(veterinarioId, fecha, EstadoTurno.CANCELADO);
    }

    @Override
    default List<Turno> buscarPorVeterinarioIdYFecha(Long veterinarioId, LocalDateTime desde, LocalDateTime hasta) {
        return findByVeterinarioIdAndFechaBetweenOrderByFechaAsc(veterinarioId, desde, hasta);
    }
}
