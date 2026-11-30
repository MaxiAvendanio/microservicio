package com.patitas.application;

import com.patitas.domain.exception.MascotaNotFoundException;
import com.patitas.domain.model.Mascota;
import com.patitas.domain.port.in.MascotaService;
import com.patitas.domain.port.out.MascotaRepositoryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MascotaServiceImpl implements MascotaService {

    private final MascotaRepositoryPort mascotaRepository;

    @Override
    public List<Mascota> listarTodos() {
        return mascotaRepository.buscarTodos();
    }

    @Override
    public Mascota buscarPorId(Long id) {
        Mascota mascota = mascotaRepository.buscarPorId(id);
        if (mascota == null) {
            throw new MascotaNotFoundException(id);
        }
        return mascota;
    }


    @Override
    @Transactional
    public Mascota guardar(Mascota mascota) {
        return mascotaRepository.guardar(mascota);
    }

    @Override
    @Transactional
    public Mascota actualizar(Long id, Mascota mascota) {
        Mascota existente = buscarPorId(id);
        existente.setNombre(mascota.getNombre());
        existente.setEspecie(mascota.getEspecie());
        existente.setRaza(mascota.getRaza());
        existente.setFechaNacimiento(mascota.getFechaNacimiento());
        existente.setDuenioId(mascota.getDuenioId());
        return mascotaRepository.guardar(existente);
    }

    @Override
    @Transactional
    public void eliminarPorId(Long id) {
        Mascota mascota = mascotaRepository.buscarPorId(id);
        if (mascota == null) {
            throw new MascotaNotFoundException(id);
        }
        mascotaRepository.eliminarPorId(id);
    }

    @Override
    public List<Mascota> buscarPorDuenioId(Long duenioId) {
        return mascotaRepository.buscarPorDuenioId(duenioId);
    }

}
