package com.gamehub.store.dto;

import java.util.List;

public class AdminPedidoCreateDTO {

    private String correoCliente;
    private String estado;
    private List<ItemRequest> items;

    public String getCorreoCliente() { return correoCliente; }
    public void setCorreoCliente(String correoCliente) { this.correoCliente = correoCliente; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public List<ItemRequest> getItems() { return items; }
    public void setItems(List<ItemRequest> items) { this.items = items; }

    public static class ItemRequest {
        private Long videojuegoId;
        private Integer cantidad;

        public Long getVideojuegoId() { return videojuegoId; }
        public void setVideojuegoId(Long videojuegoId) { this.videojuegoId = videojuegoId; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    }
}
