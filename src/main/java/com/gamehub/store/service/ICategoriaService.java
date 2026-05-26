package com.gamehub.store.service;

import com.gamehub.store.dto.CategoriaDTO;

/**
 * HERENCIA MULTIPLE DE INTERFACES:
 * Extiende IConsultable e IModificable — todos los métodos CRUD quedan
 * heredados de las interfaces base.
 */
public interface ICategoriaService
        extends IConsultable<CategoriaDTO>, IModificable<CategoriaDTO, CategoriaDTO> {
    // Hereda: findAll(), findById(), crear(), actualizar(), eliminar()
}
