package com.gamehub.store.service.impl;

import com.gamehub.store.dto.MenuOpcionDTO;
import com.gamehub.store.model.MenuOpcion;
import com.gamehub.store.repository.MenuOpcionRepository;
import com.gamehub.store.service.IMenuOpcionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * DELEGACION: delega la persistencia al repositorio MenuOpcionRepository.
 * Implementa IMenuOpcionService (contrato de interfaz).
 */
@Service
public class MenuOpcionService implements IMenuOpcionService {

    private final MenuOpcionRepository menuOpcionRepository;

    @Autowired
    public MenuOpcionService(MenuOpcionRepository menuOpcionRepository) {
        this.menuOpcionRepository = menuOpcionRepository;
    }

    /** Obtiene solo las raíces y las convierte recursivamente. */
    @Override
    public List<MenuOpcionDTO> getArbolCompleto() {
        List<MenuOpcion> raices = menuOpcionRepository.findByPadreIsNullOrderByOrdenAsc();
        return raices.stream().map(this::toDTO).toList();
    }

    /**
     * RECURSIVIDAD: cada nodo llama a toDTO() sobre sus hijos,
     * recorriendo el árbol de opciones de menú hasta las hojas.
     * Caso base: opcion.getHijos() vacío → no hay más llamadas recursivas.
     */
    private MenuOpcionDTO toDTO(MenuOpcion opcion) {
        MenuOpcionDTO dto = new MenuOpcionDTO();
        dto.setId(opcion.getId());
        dto.setNombre(opcion.getNombre());
        dto.setIcono(opcion.getIcono());
        dto.setRuta(opcion.getRuta());
        dto.setOrden(opcion.getOrden());
        dto.setPadreId(opcion.getPadre() != null ? opcion.getPadre().getId() : null);
        // Llamada recursiva: convierte cada hijo, que a su vez convierte sus propios hijos
        dto.setHijos(opcion.getHijos().stream().map(this::toDTO).toList());
        return dto;
    }
}
