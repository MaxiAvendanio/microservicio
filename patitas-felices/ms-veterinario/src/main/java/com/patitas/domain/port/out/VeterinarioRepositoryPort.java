package com.patitas.domain.port.out;

import com.patitas.domain.model.Veterinario;

import java.util.List;

public interface VeterinarioRepositoryPort {
    List<Veterinario> buscarTodos();
    Veterinario buscarPorId(Long id);
    List<Veterinario> buscarPorEspecialidad(String especialidad);
    Veterinario guardar(Veterinario veterinario);
    void eliminarPorId(Long id);
}
