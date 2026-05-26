package com.gamehub.store.controller;

import com.gamehub.store.dto.AdminDTO;
import com.gamehub.store.dto.UsuarioAdminDTO;
import com.gamehub.store.exception.ResourceNotFoundException;
import com.gamehub.store.model.Admin;
import com.gamehub.store.model.Rol;
import com.gamehub.store.model.Usuario;
import com.gamehub.store.repository.AdminRepository;
import com.gamehub.store.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminRepository adminRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public AdminController(AdminRepository adminRepository, UsuarioRepository usuarioRepository) {
        this.adminRepository = adminRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/usuarios")
    public ResponseEntity<List<UsuarioAdminDTO>> getUsuarios() {
        return ResponseEntity.ok(usuarioRepository.findAll().stream().map(this::toUsuarioDTO).toList());
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
        usuarioRepository.delete(u);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/usuarios/{id}/rol")
    public ResponseEntity<UsuarioAdminDTO> updateRol(@PathVariable Long id,
                                                     @RequestParam String rol) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
        u.setRol(Rol.valueOf(rol.toUpperCase()));
        return ResponseEntity.ok(toUsuarioDTO(usuarioRepository.save(u)));
    }

    @GetMapping("/empleados")
    public ResponseEntity<List<AdminDTO>> getEmpleados() {
        return ResponseEntity.ok(adminRepository.findAll().stream().map(this::toDTO).toList());
    }

    @PostMapping("/empleados")
    public ResponseEntity<AdminDTO> crearEmpleado(@Valid @RequestBody AdminDTO dto) {
        Admin admin = new Admin();
        admin.setNombre(dto.getNombre());
        admin.setEmail(dto.getEmail());
        admin.setCargo(dto.getCargo());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(adminRepository.save(admin)));
    }

    @GetMapping("/empleados/{id}")
    public ResponseEntity<AdminDTO> getEmpleado(@PathVariable Long id) {
        return ResponseEntity.ok(toDTO(adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin no encontrado: " + id))));
    }

    private UsuarioAdminDTO toUsuarioDTO(Usuario u) {
        UsuarioAdminDTO dto = new UsuarioAdminDTO();
        dto.setId(u.getId());
        dto.setNombre(u.getNombre());
        dto.setEmail(u.getEmail());
        dto.setRol(u.getRol().name());
        return dto;
    }

    private AdminDTO toDTO(Admin a) {
        AdminDTO dto = new AdminDTO();
        dto.setId(a.getId());
        dto.setNombre(a.getNombre());
        dto.setEmail(a.getEmail());
        dto.setCargo(a.getCargo());
        return dto;
    }
}
