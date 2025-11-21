package com.evaluacion.productosapi.service;

import com.evaluacion.productosapi.entity.Producto;
import com.evaluacion.productosapi.repository.ProductoRepository;
import com.evaluacion.productosapi.service.exception.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<Producto> listarTodos() {
        return repository.findAll();
    }

    public Producto obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    @Transactional
    public Producto crear(Producto producto) {
        return repository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto producto) {
        Producto existente = obtenerPorId(id);
        existente.setNombre(producto.getNombre());
        existente.setPrecio(producto.getPrecio());
        existente.setCantidadDisponible(producto.getCantidadDisponible());
        existente.setDescripcion(producto.getDescripcion());
        existente.setCategoria(producto.getCategoria());
        return repository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductoNoEncontradoException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public Producto vender(Long id, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a vender debe ser mayor que 0");
        }
        Producto producto = obtenerPorId(id);
        if (producto.getCantidadDisponible() < cantidad) {
            throw new StockInsuficienteException(id);
        }
        producto.setCantidadDisponible(producto.getCantidadDisponible() - cantidad);
        return repository.save(producto);
    }

    public List<Producto> obtenerPorCategoria(String categoria) {
        if (!categoria.matches("(?i)^(Tecnología|Accesorios|Oficina)$")) {
            throw new CategoriaInvalidaException(
                    "Categoría inválida. Valores permitidos: Tecnología, Accesorios, Oficina");
        }
        return repository.findByCategoriaIgnoreCase(categoria);
    }
}