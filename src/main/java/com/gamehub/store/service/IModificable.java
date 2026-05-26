package com.gamehub.store.service;

/**
 * HERENCIA MULTIPLE DE INTERFACES:
 * Define el contrato de escritura; otras interfaces lo extienden junto a IConsultable.
 */
public interface IModificable<T, D> {
    T crear(D dto);
    T actualizar(Long id, D dto);
    void eliminar(Long id);
}
