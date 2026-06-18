package com.ns.examentecnico.modules.auditoria.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_logs")
public class AuditoriaLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 50)
    private String tabla;

    // REGLA DURA: Nunca nulo. 0 en masivos.
    @Column(name = "registro_id", nullable = false)
    private Long registroId;

    @Column(nullable = false, length = 20)
    private String accion;

    // Arquitectura: Se mapea como String en Java, pero el motor SQL lo valida y almacena como JSON
    @Column(name = "payload_previo", columnDefinition = "JSON")
    private String payloadPrevio;

    @Column(name = "payload_nuevo", columnDefinition = "JSON")
    private String payloadNuevo;

    @Column(name = "ip_direccion", length = 45)
    private String ipDireccion;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getTabla() { return tabla; }
    public void setTabla(String tabla) { this.tabla = tabla; }
    public Long getRegistroId() { return registroId; }
    public void setRegistroId(Long registroId) { this.registroId = registroId; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getPayloadPrevio() { return payloadPrevio; }
    public void setPayloadPrevio(String payloadPrevio) { this.payloadPrevio = payloadPrevio; }
    public String getPayloadNuevo() { return payloadNuevo; }
    public void setPayloadNuevo(String payloadNuevo) { this.payloadNuevo = payloadNuevo; }
    public String getIpDireccion() { return ipDireccion; }
    public void setIpDireccion(String ipDireccion) { this.ipDireccion = ipDireccion; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
}