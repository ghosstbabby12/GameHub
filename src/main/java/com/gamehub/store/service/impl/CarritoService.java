package com.gamehub.store.service.impl;

import com.gamehub.store.dto.AgregarItemDTO;
import com.gamehub.store.dto.CarritoDTO;
import com.gamehub.store.dto.ItemCarritoDTO;
import com.gamehub.store.dto.ItemPedidoDTO;
import com.gamehub.store.dto.PedidoDTO;
import com.gamehub.store.exception.ResourceNotFoundException;
import com.gamehub.store.exception.StockInsuficienteException;
import com.gamehub.store.model.*;
import com.gamehub.store.repository.*;
import com.gamehub.store.service.ICarritoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CarritoService implements ICarritoService {

    private final CarritoRepository carritoRepository;
    private final VideojuegoRepository videojuegoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    @Autowired
    public CarritoService(CarritoRepository carritoRepository,
                          VideojuegoRepository videojuegoRepository,
                          ClienteRepository clienteRepository,
                          PedidoRepository pedidoRepository) {
        this.carritoRepository = carritoRepository;
        this.videojuegoRepository = videojuegoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    public CarritoDTO getCarrito(String email) {
        return toDTO(getOrCreateCarrito(email));
    }

    @Override
    @Transactional
    public CarritoDTO agregarItem(String email, AgregarItemDTO dto) {
        Carrito carrito = getOrCreateCarrito(email);
        Videojuego vj = getVjOrThrow(dto.getVideojuegoId());

        if (vj.getStock() < dto.getCantidad())
            throw new StockInsuficienteException(vj.getTitulo(), dto.getCantidad(), vj.getStock());

        carrito.getItems().stream()
                .filter(i -> i.getVideojuego().getId().equals(vj.getId()))
                .findFirst()
                .ifPresentOrElse(
                        i -> i.setCantidad(i.getCantidad() + dto.getCantidad()),
                        () -> {
                            ItemCarrito item = new ItemCarrito();
                            item.setCarrito(carrito);
                            item.setVideojuego(vj);
                            item.setCantidad(dto.getCantidad());
                            item.setPrecioUnitario(vj.getPrecio());
                            carrito.getItems().add(item);
                        });

        carrito.setFechaActualizacion(LocalDateTime.now());
        return toDTO(carritoRepository.save(carrito));
    }

    @Override
    @Transactional
    public CarritoDTO actualizarItem(String email, Long itemId, Integer cantidad) {
        Carrito carrito = getOrCreateCarrito(email);
        ItemCarrito item = carrito.getItems().stream()
                .filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item no encontrado: " + itemId));

        if (cantidad <= 0) {
            carrito.getItems().remove(item);
        } else {
            if (item.getVideojuego().getStock() < cantidad)
                throw new StockInsuficienteException(
                        item.getVideojuego().getTitulo(), cantidad, item.getVideojuego().getStock());
            item.setCantidad(cantidad);
        }
        carrito.setFechaActualizacion(LocalDateTime.now());
        return toDTO(carritoRepository.save(carrito));
    }

    @Override
    @Transactional
    public CarritoDTO eliminarItem(String email, Long itemId) {
        Carrito carrito = getOrCreateCarrito(email);
        carrito.getItems().removeIf(i -> i.getId().equals(itemId));
        carrito.setFechaActualizacion(LocalDateTime.now());
        return toDTO(carritoRepository.save(carrito));
    }

    @Override
    @Transactional
    public void vaciarCarrito(String email) {
        Carrito carrito = getOrCreateCarrito(email);
        carrito.getItems().clear();
        carrito.setFechaActualizacion(LocalDateTime.now());
        carritoRepository.save(carrito);
    }

    @Override
    @Transactional
    public PedidoDTO checkout(String email) {
        Carrito carrito = getOrCreateCarrito(email);
        if (carrito.getItems().isEmpty()) throw new IllegalStateException("El carrito está vacío");

        Cliente cliente = clienteRepository.findByCorreo(email).orElseGet(() -> {
            Cliente c = new Cliente();
            c.setNombre(email);
            c.setCorreo(email);
            return clienteRepository.save(c);
        });

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);

        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito ic : carrito.getItems()) {
            Videojuego vj = ic.getVideojuego();
            if (vj.getStock() < ic.getCantidad())
                throw new StockInsuficienteException(vj.getTitulo(), ic.getCantidad(), vj.getStock());

            vj.setStock(vj.getStock() - ic.getCantidad());
            videojuegoRepository.save(vj);

            ItemPedido ip = new ItemPedido();
            ip.setPedido(pedido);
            ip.setVideojuego(vj);
            ip.setCantidad(ic.getCantidad());
            ip.setPrecioUnitario(ic.getPrecioUnitario());
            ip.setSubtotal(ic.getPrecioUnitario().multiply(BigDecimal.valueOf(ic.getCantidad())));
            pedido.getItems().add(ip);
            total = total.add(ip.getSubtotal());
        }
        pedido.setTotal(total);
        Pedido saved = pedidoRepository.save(pedido);

        carrito.getItems().clear();
        carrito.setFechaActualizacion(LocalDateTime.now());
        carritoRepository.save(carrito);

        return toPedidoDTO(saved);
    }

    private Carrito getOrCreateCarrito(String email) {
        return carritoRepository.findByUsuarioEmail(email).orElseGet(() -> {
            Carrito c = new Carrito();
            c.setUsuarioEmail(email);
            c.setFechaActualizacion(LocalDateTime.now());
            return carritoRepository.save(c);
        });
    }

    private Videojuego getVjOrThrow(Long id) {
        return videojuegoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Videojuego no encontrado: " + id));
    }

    private CarritoDTO toDTO(Carrito carrito) {
        CarritoDTO dto = new CarritoDTO();
        dto.setId(carrito.getId());
        dto.setUsuarioEmail(carrito.getUsuarioEmail());
        dto.setFechaActualizacion(carrito.getFechaActualizacion());

        List<ItemCarritoDTO> items = carrito.getItems().stream().map(i -> {
            ItemCarritoDTO id = new ItemCarritoDTO();
            id.setId(i.getId());
            id.setVideojuegoId(i.getVideojuego().getId());
            id.setVideojuegoTitulo(i.getVideojuego().getTitulo());
            id.setImagenUrl(i.getVideojuego().getImagenUrl());
            id.setCantidad(i.getCantidad());
            id.setPrecioUnitario(i.getPrecioUnitario());
            id.setSubtotal(i.getPrecioUnitario().multiply(BigDecimal.valueOf(i.getCantidad())));
            return id;
        }).toList();

        dto.setItems(items);
        dto.setTotal(items.stream().map(ItemCarritoDTO::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add));
        return dto;
    }

    private PedidoDTO toPedidoDTO(Pedido p) {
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
