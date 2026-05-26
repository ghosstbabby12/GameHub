package com.gamehub.store.repository;

import com.gamehub.store.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByClienteCorreo(String correo);
}
