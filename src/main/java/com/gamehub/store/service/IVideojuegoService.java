package com.gamehub.store.service;

import com.gamehub.store.dto.VideojuegoCreateDTO;
import com.gamehub.store.dto.VideojuegoDTO;

import java.util.List;

/**
 * HERENCIA MULTIPLE DE INTERFACES:
 * Extiende IConsultable (lectura) e IModificable (escritura) al mismo tiempo,
 * demostrando herencia múltiple de interfaces en Java.
 */
public interface IVideojuegoService
        extends IConsultable<VideojuegoDTO>, IModificable<VideojuegoDTO, VideojuegoCreateDTO> {

    List<VideojuegoDTO> buscarPorTitulo(String titulo);
    List<VideojuegoDTO> findByCategoria(Long categoriaId);
    List<VideojuegoDTO> findByPlataforma(String plataforma);
}
