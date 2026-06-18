package com.ns.examentecnico.modules.rbac.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "opciones")
public class Opcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    // Arquitectura: Se usa para mapear en backend con @PreAuthorize("hasAuthority('PRODUCTOS_EDITAR')")
    @NotBlank
    @Column(name = "codigo_modulo", nullable = false, unique = true, length = 50)
    private String codigoModulo;

    @NotBlank
    @Column(name = "ruta_frontend", nullable = false, length = 100)
    private String rutaFrontend;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCodigoModulo() { return codigoModulo; }
    public void setCodigoModulo(String codigoModulo) { this.codigoModulo = codigoModulo; }
    public String getRutaFrontend() { return rutaFrontend; }
    public void setRutaFrontend(String rutaFrontend) { this.rutaFrontend = rutaFrontend; }
}