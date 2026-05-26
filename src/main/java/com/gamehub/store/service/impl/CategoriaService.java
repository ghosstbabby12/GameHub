package com.gamehub.store.service.impl;

import com.gamehub.store.dto.CategoriaDTO;
import com.gamehub.store.exception.ResourceNotFoundException;
import com.gamehub.store.model.Categoria;
import com.gamehub.store.repository.CategoriaRepository;
import com.gamehub.store.service.ICategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService implements ICategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Autowired
    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<CategoriaDTO> findAll() {
        return categoriaRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public CategoriaDTO findById(Long id) {
        return toDTO(getOrThrow(id));
    }

    @Override
    @Transactional
    public CategoriaDTO crear(CategoriaDTO dto) {
        Categoria cat = new Categoria();
        cat.setNombre(dto.getNombre());
        cat.setDescripcion(dto.getDescripcion());
        return toDTO(categoriaRepository.save(cat));
    }

    @Override
    @Transactional
    public CategoriaDTO actualizar(Long id, CategoriaDTO dto) {
        Categoria cat = getOrThrow(id);
        cat.setNombre(dto.getNombre());
        cat.setDescripcion(dto.getDescripcion());
        return toDTO(categoriaRepository.save(cat));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        categoriaRepository.delete(getOrThrow(id));
    }

    private Categoria getOrThrow(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
    }

    private CategoriaDTO toDTO(Categoria c) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.setId(c.getId());
        dto.setNombre(c.getNombre());
        dto.setDescripcion(c.getDescripcion());
        return dto;
    }
}
