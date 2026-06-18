package com.ns.examentecnico.modules.auditoria.repositories;

import com.ns.examentecnico.modules.auditoria.entities.AuditoriaLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaLogRepository extends JpaRepository<AuditoriaLog, Long> {
    // Solo operaciones de inserción y lectura, NUNCA se actualiza o borra un log.
}