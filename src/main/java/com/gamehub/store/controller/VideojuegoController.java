package com.gamehub.store.controller;

import com.gamehub.store.dto.VideojuegoCreateDTO;
import com.gamehub.store.dto.VideojuegoDTO;
import com.gamehub.store.service.IVideojuegoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videojuegos")
public class VideojuegoController {

    private final IVideojuegoService videojuegoService;

    @Autowired
    public VideojuegoController(IVideojuegoService videojuegoService) {
        this.videojuegoService = videojuegoService;
    }

    @GetMapping
    public ResponseEntity<List<VideojuegoDTO>> findAll() {
        return ResponseEntity.ok(videojuegoService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VideojuegoDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(videojuegoService.findById(id));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<VideojuegoDTO>> buscar(@RequestParam String titulo) {
        return ResponseEntity.ok(videojuegoService.buscarPorTitulo(titulo));
    }

    @GetMapping("/categoria/{id}")
    public ResponseEntity<List<VideojuegoDTO>> byCategoria(@PathVariable Long id) {
        return ResponseEntity.ok(videojuegoService.findByCategoria(id));
    }

    @GetMapping("/plataforma/{plataforma}")
    public ResponseEntity<List<VideojuegoDTO>> byPlataforma(@PathVariable String plataforma) {
        return ResponseEntity.ok(videojuegoService.findByPlataforma(plataforma));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideojuegoDTO> crear(@Valid @RequestBody VideojuegoCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(videojuegoService.crear(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideojuegoDTO> actualizar(@PathVariable Long id,
                                                    @Valid @RequestBody VideojuegoCreateDTO dto) {
        return ResponseEntity.ok(videojuegoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        videojuegoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
