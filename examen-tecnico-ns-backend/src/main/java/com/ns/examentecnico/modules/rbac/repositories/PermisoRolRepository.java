package com.ns.examentecnico.modules.rbac.repositories;

import com.ns.examentecnico.modules.rbac.entities.PermisoRol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermisoRolRepository extends JpaRepository<PermisoRol, Long> {
    
    // Arquitectura: Extrae toda la matriz de permisos asociada a un rol específico
    // para inyectarla en el token JWT y en el contexto de Spring Security.
    List<PermisoRol> findByRolId(Long rolId);
}