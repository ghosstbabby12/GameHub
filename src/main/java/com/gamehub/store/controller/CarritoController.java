package com.gamehub.store.controller;

import com.gamehub.store.dto.AgregarItemDTO;
import com.gamehub.store.dto.CarritoDTO;
import com.gamehub.store.dto.PedidoDTO;
import com.gamehub.store.service.ICarritoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    private final ICarritoService carritoService;

    @Autowired
    public CarritoController(ICarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public ResponseEntity<CarritoDTO> getCarrito(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(carritoService.getCarrito(user.getUsername()));
    }

    @PostMapping("/agregar")
    public ResponseEntity<CarritoDTO> agregar(@AuthenticationPrincipal UserDetails user,
                                              @Valid @RequestBody AgregarItemDTO dto) {
        return ResponseEntity.ok(carritoService.agregarItem(user.getUsername(), dto));
    }

    @PutMapping("/item/{id}")
    public ResponseEntity<CarritoDTO> actualizarItem(@AuthenticationPrincipal UserDetails user,
                                                     @PathVariable Long id,
                                                     @RequestParam Integer cantidad) {
        return ResponseEntity.ok(carritoService.actualizarItem(user.getUsername(), id, cantidad));
    }

    @DeleteMapping("/item/{id}")
    public ResponseEntity<CarritoDTO> eliminarItem(@AuthenticationPrincipal UserDetails user,
                                                   @PathVariable Long id) {
        return ResponseEntity.ok(carritoService.eliminarItem(user.getUsername(), id));
    }

    @DeleteMapping("/vaciar")
    public ResponseEntity<Void> vaciar(@AuthenticationPrincipal UserDetails user) {
        carritoService.vaciarCarrito(user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/checkout")
    public ResponseEntity<PedidoDTO> checkout(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(carritoService.checkout(user.getUsername()));
    }
}
