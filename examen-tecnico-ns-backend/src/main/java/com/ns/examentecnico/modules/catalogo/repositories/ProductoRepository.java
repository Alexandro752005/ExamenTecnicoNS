package com.ns.examentecnico.modules.catalogo.repositories;

import com.ns.examentecnico.modules.catalogo.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    // Regla Dura: Queries nativas que respetan el Soft Delete (Estado = 'ACTIVO')
    List<Producto> findByEstado(String estado);
    Optional<Producto> findByIdAndEstado(Long id, String estado);
}