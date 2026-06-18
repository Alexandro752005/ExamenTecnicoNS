package com.ns.examentecnico.modules.catalogo.dtos;

import com.ns.examentecnico.modules.catalogo.entities.Producto;
import java.math.BigDecimal;

// Arquitectura: DTO de salida puro JSON. Evita exponer metadatos de auditoría al cliente si no son necesarios,
// y rompe ciclos de serialización de Hibernate.
public class ProductoResponseDTO {
    
    private Long id;
    private String nombre;
    private BigDecimal precio;
    private Integer stock;
    private String estado;

    public ProductoResponseDTO(Producto producto) {
        this.id = producto.getId();
        this.nombre = producto.getNombre();
        this.precio = producto.getPrecio();
        this.stock = producto.getStock();
        this.estado = producto.getEstado();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecio() { return precio; }
    public Integer getStock() { return stock; }
    public String getEstado() { return estado; }
}