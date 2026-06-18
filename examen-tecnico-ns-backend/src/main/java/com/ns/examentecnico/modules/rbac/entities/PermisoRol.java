package com.ns.examentecnico.modules.rbac.entities;

import com.ns.examentecnico.shared.entities.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "permisos_rol", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"rol_id", "opcion_id"}) // Regla BD: No duplicar la matriz
})
public class PermisoRol extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "opcion_id", nullable = false)
    private Opcion opcion;

    // RBAC Granular - Permisos Booleanos
    @Column(nullable = false)
    private Boolean ver = false;

    @Column(nullable = false)
    private Boolean crear = false;

    @Column(nullable = false)
    private Boolean editar = false;

    @Column(nullable = false)
    private Boolean eliminar = false;

    @Column(nullable = false)
    private Boolean exportar = false;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Opcion getOpcion() { return opcion; }
    public void setOpcion(Opcion opcion) { this.opcion = opcion; }
    public Boolean getVer() { return ver; }
    public void setVer(Boolean ver) { this.ver = ver; }
    public Boolean getCrear() { return crear; }
    public void setCrear(Boolean crear) { this.crear = crear; }
    public Boolean getEditar() { return editar; }
    public void setEditar(Boolean editar) { this.editar = editar; }
    public Boolean getEliminar() { return eliminar; }
    public void setEliminar(Boolean eliminar) { this.eliminar = eliminar; }
    public Boolean getExportar() { return exportar; }
    public void setExportar(Boolean exportar) { this.exportar = exportar; }
}