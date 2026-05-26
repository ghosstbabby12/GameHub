package com.gamehub.store.service.impl;

import com.gamehub.store.dto.VideojuegoCreateDTO;
import com.gamehub.store.dto.VideojuegoDTO;
import com.gamehub.store.exception.ResourceNotFoundException;
import com.gamehub.store.model.*;
import com.gamehub.store.repository.CategoriaRepository;
import com.gamehub.store.repository.VideojuegoRepository;
import com.gamehub.store.service.IVideojuegoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VideojuegoService implements IVideojuegoService {

    private final VideojuegoRepository videojuegoRepository;
    private final CategoriaRepository categoriaRepository;

    @Autowired
    public VideojuegoService(VideojuegoRepository videojuegoRepository,
                             CategoriaRepository categoriaRepository) {
        this.videojuegoRepository = videojuegoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public List<VideojuegoDTO> findAll() {
        return videojuegoRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public VideojuegoDTO findById(Long id) {
        return toDTO(getOrThrow(id));
    }

    @Override
    public List<VideojuegoDTO> buscarPorTitulo(String titulo) {
        return videojuegoRepository.findByTituloContainingIgnoreCase(titulo).stream().map(this::toDTO).toList();
    }

    @Override
    public List<VideojuegoDTO> findByCategoria(Long categoriaId) {
        return videojuegoRepository.findByCategoriaId(categoriaId).stream().map(this::toDTO).toList();
    }

    @Override
    public List<VideojuegoDTO> findByPlataforma(String plataforma) {
        return videojuegoRepository.findByPlataforma(Plataforma.valueOf(plataforma.toUpperCase()))
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public VideojuegoDTO crear(VideojuegoCreateDTO dto) {
        return toDTO(videojuegoRepository.save(buildFromDTO(new Videojuego(), dto)));
    }

    @Override
    @Transactional
    public VideojuegoDTO actualizar(Long id, VideojuegoCreateDTO dto) {
        return toDTO(videojuegoRepository.save(buildFromDTO(getOrThrow(id), dto)));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        videojuegoRepository.delete(getOrThrow(id));
    }

    private Videojuego buildFromDTO(Videojuego vj, VideojuegoCreateDTO dto) {
        vj.setTitulo(dto.getTitulo());
        vj.setDescripcion(dto.getDescripcion());
        vj.setPrecio(dto.getPrecio());
        vj.setStock(dto.getStock());
        vj.setPlataforma(Plataforma.valueOf(dto.getPlataforma().toUpperCase()));
        vj.setImagenUrl(dto.getImagenUrl());
        vj.setFechaLanzamiento(dto.getFechaLanzamiento());
        if (dto.getDisponible() != null) vj.setDisponible(dto.getDisponible());
        if (dto.getGenero() != null) vj.setGenero(Genero.valueOf(dto.getGenero().toUpperCase()));
        if (dto.getCategoriaId() != null) {
            vj.setCategoria(categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + dto.getCategoriaId())));
        }
        return vj;
    }

    private Videojuego getOrThrow(Long id) {
        return videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Videojuego no encontrado: " + id));
    }

    VideojuegoDTO toDTO(Videojuego vj) {
        VideojuegoDTO dto = new VideojuegoDTO();
        dto.setId(vj.getId());
        dto.setTitulo(vj.getTitulo());
        dto.setDescripcion(vj.getDescripcion());
        dto.setPrecio(vj.getPrecio());
        dto.setStock(vj.getStock());
        dto.setPlataforma(vj.getPlataforma() != null ? vj.getPlataforma().name() : null);
        dto.setImagenUrl(vj.getImagenUrl());
        dto.setFechaLanzamiento(vj.getFechaLanzamiento());
        dto.setGenero(vj.getGenero() != null ? vj.getGenero().name() : null);
        dto.setDisponible(vj.getDisponible());
        if (vj.getCategoria() != null) {
            dto.setCategoriaId(vj.getCategoria().getId());
            dto.setCategoriaNombre(vj.getCategoria().getNombre());
        }
        return dto;
    }
}
