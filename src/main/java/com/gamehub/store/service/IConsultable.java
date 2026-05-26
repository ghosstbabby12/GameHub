package com.gamehub.store.service;

import java.util.List;

/**
 * HERENCIA MULTIPLE DE INTERFACES:
 * Define el contrato de lectura; otras interfaces lo extienden junto a IModificable.
 */
public interface IConsultable<T> {
    List<T> findAll();
    T findById(Long id);
}
