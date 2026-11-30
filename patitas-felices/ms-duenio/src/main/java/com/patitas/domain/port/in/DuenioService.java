package com.patitas.domain.port.in;

import com.patitas.domain.model.Duenio;

import java.util.List;
import java.util.Optional;

//Puerta de entrada. Define QUE se puede hacer con los duenios y no COMO
public interface DuenioService {

    List<Duenio> listarTodos();
    Duenio guardar(Duenio duenio);
    Duenio actualizar(Long id, Duenio duenio);
    void eliminarPorId(Long id);
    Duenio buscarPorId(Long id);
    Optional<Duenio> buscarPorEmail(String email);
    Optional<Duenio> buscarPorNombre(String name);
    Optional<Duenio> buscarPorNombreYApellido(String name, String apellido);
    boolean existePorEmail(String email);
    boolean existePorCedula(String cedula);
}
