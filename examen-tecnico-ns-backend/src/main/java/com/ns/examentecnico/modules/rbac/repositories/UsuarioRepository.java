package com.ns.examentecnico.modules.rbac.repositories;

import com.ns.examentecnico.modules.rbac.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    // Retorna un Optional para evitar NullPointerExceptions y facilitar el manejo en el UserDetailsService
    Optional<Usuario> findByUsername(String username);
}