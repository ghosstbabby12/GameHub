package com.gamehub.store.service.impl;

import com.gamehub.store.dto.AdminPedidoCreateDTO;
import com.gamehub.store.dto.ItemPedidoDTO;
import com.gamehub.store.dto.PedidoDTO;
import com.gamehub.store.exception.ResourceNotFoundException;
import com.gamehub.store.model.*;
import com.gamehub.store.repository.ClienteRepository;
import com.gamehub.store.repository.PedidoRepository;
import com.gamehub.store.repository.VideojuegoRepository;
import com.gamehub.store.service.IPedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService implements IPedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final VideojuegoRepository videojuegoRepository;

    @Autowired
    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteRepository clienteRepository,
                         VideojuegoRepository videojuegoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.videojuegoRepository = videojuegoRepository;
    }

    @Override
    public List<PedidoDTO> findAll() {
        return pedidoRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public PedidoDTO findById(Long id) {
        return toDTO(getOrThrow(id));
    }

    @Override
    public List<PedidoDTO> findByCliente(String correo) {
        return pedidoRepository.findByClienteCorreo(correo).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public PedidoDTO cambiarEstado(Long id, String estado) {
        Pedido pedido = getOrThrow(id);
        pedido.setEstado(EstadoPedido.valueOf(estado.toUpperCase()));
        return toDTO(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional
    public PedidoDTO crearAdmin(AdminPedidoCreateDTO dto) {
        Cliente cliente = clienteRepository.findByCorreo(dto.getCorreoCliente())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con correo: " + dto.getCorreoCliente()));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(dto.getEstado() != null
                ? EstadoPedido.valueOf(dto.getEstado().toUpperCase())
                : EstadoPedido.PENDIENTE);

        List<ItemPedido> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (AdminPedidoCreateDTO.ItemRequest ir : dto.getItems()) {
            Videojuego vj = videojuegoRepository.findById(ir.getVideojuegoId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Videojuego no encontrado: " + ir.getVideojuegoId()));
            BigDecimal precioUnit = vj.getPrecio();
            BigDecimal subtotal = precioUnit.multiply(BigDecimal.valueOf(ir.getCantidad()));

            ItemPedido item = new ItemPedido();
            item.setVideojuego(vj);
            item.setCantidad(ir.getCantidad());
            item.setPrecioUnitario(precioUnit);
            item.setSubtotal(subtotal);
            item.setPedido(pedido);
            items.add(item);
            total = total.add(subtotal);
        }

        pedido.setItems(items);
        pedido.setTotal(total);
        return toDTO(pedidoRepository.save(pedido));
    }

    @Override
    @Transactional
    public void deletePedido(Long id) {
        Pedido pedido = getOrThrow(id);
        pedidoRepository.delete(pedido);
    }

    private Pedido getOrThrow(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado: " + id));
    }

    private PedidoDTO toDTO(Pedido p) {
        PedidoDTO dto = new PedidoDTO();
        dto.setId(p.getId());
        dto.setFecha(p.getFecha());
        dto.setTotal(p.getTotal());
        dto.setEstado(p.getEstado().name());
        dto.setClienteNombre(p.getCliente().getNombre());
        dto.setClienteCorreo(p.getCliente().getCorreo());
        dto.setItems(p.getItems().stream().map(i -> {
            ItemPedidoDTO ip = new ItemPedidoDTO();
            ip.setId(i.getId());
            ip.setVideojuegoId(i.getVideojuego().getId());
            ip.setVideojuegoTitulo(i.getVideojuego().getTitulo());
            ip.setCantidad(i.getCantidad());
            ip.setPrecioUnitario(i.getPrecioUnitario());
            ip.setSubtotal(i.getSubtotal());
            return ip;
        }).toList());
        return dto;
    }
}
