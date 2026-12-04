package com.patitas.ms_auth.adapter.out.persitance;

import com.patitas.ms_auth.domain.model.Usuario;
import com.patitas.ms_auth.domain.port.out.UsuarioRepositoryPort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, UsuarioRepositoryPort {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    @Override
    default Usuario guardar(Usuario usuario) {
        return save(usuario);
    }
}
