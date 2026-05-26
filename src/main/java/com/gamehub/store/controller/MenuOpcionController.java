package com.gamehub.store.controller;

import com.gamehub.store.dto.MenuOpcionDTO;
import com.gamehub.store.service.IMenuOpcionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DELEGACION: delega la lógica al contrato IMenuOpcionService,
 * sin acoplarse a la implementación concreta.
 */
@RestController
@RequestMapping("/api/menu")
public class MenuOpcionController {

    private final IMenuOpcionService menuOpcionService;

    @Autowired
    public MenuOpcionController(IMenuOpcionService menuOpcionService) {
        this.menuOpcionService = menuOpcionService;
    }

    @GetMapping
    public ResponseEntity<List<MenuOpcionDTO>> getMenu() {
        return ResponseEntity.ok(menuOpcionService.getArbolCompleto());
    }
}
