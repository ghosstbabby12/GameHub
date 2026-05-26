package com.gamehub.store.repository;

import com.gamehub.store.model.Plataforma;
import com.gamehub.store.model.Videojuego;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideojuegoRepository extends JpaRepository<Videojuego, Long> {
    List<Videojuego> findByTituloContainingIgnoreCase(String titulo);
    List<Videojuego> findByCategoriaId(Long categoriaId);
    List<Videojuego> findByPlataforma(Plataforma plataforma);
}
