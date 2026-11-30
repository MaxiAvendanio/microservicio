package com.patitas.domain.port.in;

import com.patitas.domain.model.Veterinario;

import java.util.List;

public interface VeterinarioService {
    List<Veterinario> listarTodos();
    Veterinario buscarPorId(Long id);
    List<Veterinario> buscarPorEspecialidad(String especialidad);
    Veterinario guardar(Veterinario veterinario);
    Veterinario actualizar(Long id, Veterinario veterinario);
    void eliminarPorId(Long id);
}
