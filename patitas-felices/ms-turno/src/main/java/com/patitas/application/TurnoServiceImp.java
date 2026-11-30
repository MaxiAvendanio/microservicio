package com.patitas.application;

import com.patitas.domain.exception.*;
import com.patitas.domain.model.EstadoTurno;
import com.patitas.domain.model.Turno;
import com.patitas.domain.port.in.TurnoService;
import com.patitas.domain.port.out.MascotaServicePort;
import com.patitas.domain.port.out.TurnoRepositoryPort;
import com.patitas.domain.port.out.VeterinarioServicePort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TurnoServiceImp implements TurnoService {
    private final TurnoRepositoryPort turnoRepository;
    private final MascotaServicePort mascotaService;
    private final VeterinarioServicePort veterinarioService;

    @Override
    public List<Turno> listarTodos() {
        return turnoRepository.buscarTodos();
    }

    @Override
    public Turno buscarPorId(Long id) {
        Turno turno = turnoRepository.buscarPorId(id);
        if (turno == null) {
            throw new TurnoNotFoundException(id);
        }
        return turno;
    }

    @Override
    public List<Turno> buscarPorVeterinarioIdYFecha(Long veterinarioId, LocalDate fecha) {
        return turnoRepository.buscarPorVeterinarioIdYFecha(
                veterinarioId,
                fecha.atStartOfDay(),
                fecha.plusDays(1).atStartOfDay().minusNanos(1));
    }

    @Override
    public List<Turno> buscarPorVeterinarioId(Long veterinarioId) {
        return turnoRepository.buscarPorVeterinarioId(veterinarioId);
    }

    @Override
    public List<Turno> buscarPorMascotaId(Long mascotaId) {
        return turnoRepository.buscarPorMascotaId(mascotaId);
    }

    @Override
    @Transactional
    public Turno guardar(Turno turno) {
        if (!mascotaService.existePorId(turno.getMascotaId())) {
            throw new MascotaNotFoundException(turno.getMascotaId());
        }

        if (!veterinarioService.existePorId(turno.getVeterinarioId())) {
            throw new VeterinarioNotFoundException(turno.getVeterinarioId());
        }

        if (!turnoRepository.estaDisponible(turno.getVeterinarioId(), turno.getFecha())) {
            throw new TurnoVeterinarioNotAvailableException();
        }

        turno.setEstado(EstadoTurno.PENDIENTE);
        return turnoRepository.guardar(turno);
    }

    @Override
    @Transactional
    public Turno cancelar(Long id) {
        Turno turno = buscarPorId(id);
        turno.setEstado(EstadoTurno.CANCELADO);
        return turnoRepository.guardar(turno);
    }

    @Override
    @Transactional
    public Turno actualizar(Long id, Turno turno) {
        Turno existente = buscarPorId(id);
        existente.setFecha(turno.getFecha());
        existente.setMascotaId(turno.getMascotaId());
        existente.setVeterinarioId(turno.getVeterinarioId());
        existente.setMotivo(turno.getMotivo());
        return turnoRepository.guardar(existente);
    }
}
