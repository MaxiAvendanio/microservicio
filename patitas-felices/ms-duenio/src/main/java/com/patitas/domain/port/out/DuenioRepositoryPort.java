package com.patitas.domain.port.out;


import com.patitas.domain.model.Duenio;

import java.util.List;
import java.util.Optional;

public interface DuenioRepositoryPort {
    List<Duenio> buscarTodos();
    Duenio buscarPorId(Long id);
    Optional<Duenio> buscarPorNombre(String nombre);
    Optional<Duenio> buscarPorEmail(String email);
    Optional<Duenio> buscarPorNombreYApellido(String nombre, String apellido);
    boolean existePorCedula(String cedula);
    boolean existePorEmail(String email);
    Duenio guardar(Duenio duenio);
    void eliminarPorId(Long id);
}
