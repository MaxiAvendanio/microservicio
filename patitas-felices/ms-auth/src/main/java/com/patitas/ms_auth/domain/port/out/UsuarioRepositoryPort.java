package com.patitas.ms_auth.domain.port.out;

import com.patitas.ms_auth.domain.model.Usuario;

import java.util.Optional;

public interface UsuarioRepositoryPort {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Usuario guardar(Usuario usuario);
}
