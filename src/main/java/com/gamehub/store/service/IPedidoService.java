package com.gamehub.store.service;

import com.gamehub.store.dto.AdminPedidoCreateDTO;
import com.gamehub.store.dto.PedidoDTO;

import java.util.List;

public interface IPedidoService {
    List<PedidoDTO> findAll();
    PedidoDTO findById(Long id);
    List<PedidoDTO> findByCliente(String correo);
    PedidoDTO cambiarEstado(Long id, String estado);
    PedidoDTO crearAdmin(AdminPedidoCreateDTO dto);
    void deletePedido(Long id);
}
