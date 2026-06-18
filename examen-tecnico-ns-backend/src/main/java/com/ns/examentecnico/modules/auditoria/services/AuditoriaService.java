package com.ns.examentecnico.modules.auditoria.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ns.examentecnico.modules.auditoria.entities.AuditoriaLog;
import com.ns.examentecnico.modules.auditoria.repositories.AuditoriaLogRepository;
import com.ns.examentecnico.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditoriaService {

    private final AuditoriaLogRepository logRepository;
    private final ObjectMapper objectMapper;

    public AuditoriaService(AuditoriaLogRepository logRepository) {
        this.logRepository = logRepository;
        this.objectMapper = new ObjectMapper();
        // Permite a Jackson serializar LocalDateTime correctamente en JSON
        this.objectMapper.registerModule(new JavaTimeModule()); 
    }

    // Método principal para registrar cualquier mutación en el sistema
    public void registrarAccion(String tabla, Long registroId, String accion, Object estadoPrevio, Object estadoNuevo) {
        AuditoriaLog log = new AuditoriaLog();
        log.setTabla(tabla);
        log.setRegistroId(registroId != null ? registroId : 0L); // Regla dura: Nunca nulo
        log.setAccion(accion);

        // 1. Obtener ID del Usuario del contexto JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
            log.setUsuarioId(userDetails.getUsuario().getId());
        } else {
            log.setUsuarioId(1L); // Fallback al Admin del sistema para operaciones internas
        }

        // 2. Obtener IP del Request
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            log.setIpDireccion(request.getRemoteAddr());
        }

        // 3. Serializar payloads a JSON puro
        try {
            if (estadoPrevio != null) log.setPayloadPrevio(objectMapper.writeValueAsString(estadoPrevio));
            if (estadoNuevo != null) log.setPayloadNuevo(objectMapper.writeValueAsString(estadoNuevo));
        } catch (JsonProcessingException e) {
            // En caso de fallo de serialización, guardamos un indicador para no perder el log
            log.setPayloadPrevio("{\"error\": \"Unserializable\"}");
        }

        logRepository.save(log);
    }
}