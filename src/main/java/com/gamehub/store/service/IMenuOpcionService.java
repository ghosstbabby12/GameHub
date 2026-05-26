package com.gamehub.store.service;

import com.gamehub.store.dto.MenuOpcionDTO;

import java.util.List;

/** Contrato del servicio de menú de navegación. */
public interface IMenuOpcionService {
    /** RECURSIVIDAD: construye el árbol completo de opciones de forma recursiva. */
    List<MenuOpcionDTO> getArbolCompleto();
}
