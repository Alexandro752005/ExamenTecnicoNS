package com.ns.examentecnico.modules.catalogo.services;

import com.ns.examentecnico.exception.ReglaNegocioException;
import com.ns.examentecnico.modules.auditoria.services.AuditoriaService;
import com.ns.examentecnico.modules.catalogo.dtos.ProductoRequestDTO;
import com.ns.examentecnico.modules.catalogo.dtos.ProductoResponseDTO;
import com.ns.examentecnico.modules.catalogo.entities.Producto;
import com.ns.examentecnico.modules.catalogo.repositories.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService; // Inyección para cumplir regla de rastro inmutable

    public ProductoService(ProductoRepository productoRepository, AuditoriaService auditoriaService) {
        this.productoRepository = productoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listarActivos() {
        return productoRepository.findByEstado("ACTIVO")
                .stream()
                .map(ProductoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerPorId(Long id) {
        Producto producto = productoRepository.findByIdAndEstado(id, "ACTIVO")
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado o inactivo."));
        return new ProductoResponseDTO(producto);
    }

    @Transactional
    public ProductoResponseDTO crear(ProductoRequestDTO request) {
        Producto producto = new Producto();
        producto.setNombre(request.getNombre());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setEstado("ACTIVO");
        
        Producto guardado = productoRepository.save(producto);

        // Auditoría Transaccional
        auditoriaService.registrarAccion("productos", guardado.getId(), "INSERT", null, guardado);

        return new ProductoResponseDTO(guardado);
    }

    @Transactional
    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO request) {
        Producto producto = productoRepository.findByIdAndEstado(id, "ACTIVO")
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado o inactivo."));

        // Se mapea a DTO antes de mutar la entidad para guardar la foto exacta en el payload previo JSON
        ProductoResponseDTO estadoPrevio = new ProductoResponseDTO(producto);

        producto.setNombre(request.getNombre());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        
        Producto actualizado = productoRepository.save(producto);

        // Auditoría Transaccional
        auditoriaService.registrarAccion("productos", actualizado.getId(), "UPDATE", estadoPrevio, actualizado);

        return new ProductoResponseDTO(actualizado);
    }

    @Transactional
    public void eliminarLogico(Long id) {
        Producto producto = productoRepository.findByIdAndEstado(id, "ACTIVO")
                .orElseThrow(() -> new ReglaNegocioException("Producto no encontrado o ya está inactivo."));

        ProductoResponseDTO estadoPrevio = new ProductoResponseDTO(producto);

        // Regla Dura: Solo Soft Delete. Nunca borrado físico.
        producto.setEstado("INACTIVO");
        Producto eliminado = productoRepository.save(producto);

        // Auditoría Transaccional
        auditoriaService.registrarAccion("productos", eliminado.getId(), "SOFT_DELETE", estadoPrevio, eliminado);
    }
}