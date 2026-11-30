package com.patitas.adapter.out.persistance;

import com.patitas.domain.model.Veterinario;
import com.patitas.domain.port.out.VeterinarioRepositoryPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VeterinarioRepository extends JpaRepository<Veterinario, Long>, VeterinarioRepositoryPort {

    // Consultas que genera Spring Data (los nombres tienen que seguir su convencion)
    List<Veterinario> findByEspecialidadIgnoreCase(String especialidad);

    // Implementacion del puerto
    @Override
    default List<Veterinario> buscarTodos() {
        return findAll();
    }

    @Override
    default Veterinario buscarPorId(Long id) {
        return findById(id).orElse(null);
    }

    @Override
    default List<Veterinario> buscarPorEspecialidad(String especialidad) {
        return findByEspecialidadIgnoreCase(especialidad);
    }

    @Override
    default Veterinario guardar(Veterinario veterinario) {
        return save(veterinario);
    }

    @Override
    default void eliminarPorId(Long id) {
        deleteById(id);
    }
}
