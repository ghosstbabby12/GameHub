package com.gamehub.store.service;

import com.gamehub.store.dto.AgregarItemDTO;
import com.gamehub.store.dto.CarritoDTO;
import com.gamehub.store.dto.PedidoDTO;

public interface ICarritoService {
    CarritoDTO getCarrito(String email);
    CarritoDTO agregarItem(String email, AgregarItemDTO dto);
    CarritoDTO actualizarItem(String email, Long itemId, Integer cantidad);
    CarritoDTO eliminarItem(String email, Long itemId);
    void vaciarCarrito(String email);
    PedidoDTO checkout(String email);
}
