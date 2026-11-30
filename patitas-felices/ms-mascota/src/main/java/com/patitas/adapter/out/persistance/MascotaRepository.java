package com.patitas.adapter.out.persistance;

import com.patitas.domain.model.Mascota;
import com.patitas.domain.port.out.MascotaRepositoryPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MascotaRepository extends JpaRepository<Mascota, Long>, MascotaRepositoryPort {

    // Consultas que genera Spring Data (los nombres tienen que seguir su convencion)
    List<Mascota> findByDuenioId(Long duenioId);

    // Implementacion del puerto
    @Override
    default List<Mascota> buscarTodos() {
        return findAll();
    }

    @Override
    default Mascota buscarPorId(Long id) {
        return findById(id).orElse(null);
    }

    @Override
    default List<Mascota> buscarPorDuenioId(Long duenioId) {
        return findByDuenioId(duenioId);
    }

    @Override
    default Mascota guardar(Mascota mascota) {
        return save(mascota);
    }

    @Override
    default void eliminarPorId(Long id) {
        deleteById(id);
    }
}
