package com.patitas.adapter.out.persistance;

import com.patitas.domain.model.Duenio;
import com.patitas.domain.port.out.DuenioRepositoryPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DuenioRepository extends JpaRepository<Duenio, Long>, DuenioRepositoryPort {

    // Consultas que genera Spring Data (los nombres tienen que seguir su convencion)
    Optional<Duenio> findByNombreIgnoreCase(String nombre);
    Optional<Duenio> findByEmail(String email);
    Optional<Duenio> findByNombreIgnoreCaseAndApellidoIgnoreCase(String nombre, String apellido);
    boolean existsByCedula(String cedula);
    boolean existsByEmail(String email);

    // Implementacion del puerto
    @Override
    default List<Duenio> buscarTodos() {
        return findAll();
    }

    @Override
    default Duenio buscarPorId(Long id) {
        return findById(id).orElse(null);
    }

    @Override
    default Optional<Duenio> buscarPorNombre(String nombre) {
        return findByNombreIgnoreCase(nombre);
    }

    @Override
    default Optional<Duenio> buscarPorEmail(String email) {
        return findByEmail(email);
    }

    @Override
    default Optional<Duenio> buscarPorNombreYApellido(String nombre, String apellido) {
        return findByNombreIgnoreCaseAndApellidoIgnoreCase(nombre, apellido);
    }

    @Override
    default boolean existePorCedula(String cedula) {
        return existsByCedula(cedula);
    }

    @Override
    default boolean existePorEmail(String email) {
        return existsByEmail(email);
    }

    @Override
    default Duenio guardar(Duenio duenio) {
        return save(duenio);
    }

    @Override
    default void eliminarPorId(Long id) {
        deleteById(id);
    }
}
