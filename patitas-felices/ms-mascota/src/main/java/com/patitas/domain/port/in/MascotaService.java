package com.patitas.domain.port.in;

import com.patitas.domain.model.Mascota;

import java.util.List;

public interface MascotaService {
    List<Mascota> listarTodos();
    Mascota buscarPorId(Long id);
    Mascota guardar(Mascota mascota);
    Mascota actualizar(Long id, Mascota mascota);
    void eliminarPorId(Long id);
    List<Mascota> buscarPorDuenioId(Long duenioId);
}
