package com.cenfotec.crudbackend.service;

import com.cenfotec.crudbackend.entity.Categoria;
import com.cenfotec.crudbackend.exception.ResourceNotFoundException;
import com.cenfotec.crudbackend.repository.CategoriaRepository;
import com.cenfotec.crudbackend.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository
    ) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró la categoría con id: " + id
                        )
                );
    }

    @Transactional
    public Categoria crear(Categoria categoria) {
        if (categoriaRepository.existsByNombreIgnoreCase(categoria.getNombre())) {
            throw new IllegalArgumentException(
                    "Ya existe una categoría con el nombre: " + categoria.getNombre()
            );
        }

        categoria.setId(null);

        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, Categoria categoriaActualizada) {
        Categoria categoriaExistente = buscarPorId(id);

        categoriaRepository.findByNombreIgnoreCase(categoriaActualizada.getNombre())
                .filter(categoria -> !categoria.getId().equals(id))
                .ifPresent(categoria -> {
                    throw new IllegalArgumentException(
                            "Ya existe otra categoría con el nombre: "
                                    + categoriaActualizada.getNombre()
                    );
                });

        categoriaExistente.setNombre(categoriaActualizada.getNombre());
        categoriaExistente.setDescripcion(categoriaActualizada.getDescripcion());

        return categoriaRepository.save(categoriaExistente);
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarPorId(id);

        if (!productoRepository.findByCategoriaId(id).isEmpty()) {
            throw new IllegalStateException(
                    "No se puede eliminar la categoría porque tiene productos asociados"
            );
        }

        categoriaRepository.delete(categoria);
    }
}