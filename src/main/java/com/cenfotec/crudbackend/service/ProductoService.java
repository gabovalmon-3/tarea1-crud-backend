package com.cenfotec.crudbackend.service;

import com.cenfotec.crudbackend.entity.Categoria;
import com.cenfotec.crudbackend.entity.Producto;
import com.cenfotec.crudbackend.exception.ResourceNotFoundException;
import com.cenfotec.crudbackend.repository.CategoriaRepository;
import com.cenfotec.crudbackend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository
    ) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el producto con id: " + id
                        )
                );
    }

    @Transactional
    public Producto crear(Producto producto) {
        if (productoRepository.existsByNombreIgnoreCase(producto.getNombre())) {
            throw new IllegalArgumentException(
                    "Ya existe un producto con el nombre: " + producto.getNombre()
            );
        }

        Long categoriaId = producto.getCategoria().getId();

        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró la categoría con id: " + categoriaId
                        )
                );

        producto.setId(null);
        producto.setCategoria(categoria);

        return productoRepository.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto productoActualizado) {
        Producto productoExistente = buscarPorId(id);

        productoRepository
                .findByNombreIgnoreCase(productoActualizado.getNombre())
                .filter(producto -> !producto.getId().equals(id))
                .ifPresent(producto -> {
                    throw new IllegalArgumentException(
                            "Ya existe otro producto con el nombre: "
                                    + productoActualizado.getNombre()
                    );
                });

        Long categoriaId = productoActualizado.getCategoria().getId();

        Categoria categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró la categoría con id: " + categoriaId
                        )
                );

        productoExistente.setNombre(productoActualizado.getNombre());
        productoExistente.setDescripcion(productoActualizado.getDescripcion());
        productoExistente.setPrecio(productoActualizado.getPrecio());
        productoExistente.setCantidadStock(
                productoActualizado.getCantidadStock()
        );
        productoExistente.setCategoria(categoria);

        return productoRepository.save(productoExistente);
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarPorId(id);
        productoRepository.delete(producto);
    }
}