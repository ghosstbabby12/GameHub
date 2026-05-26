package com.gamehub.store.dto;

import java.util.ArrayList;
import java.util.List;

public class MenuOpcionDTO {
    private Long id;
    private String nombre;
    private String icono;
    private String ruta;
    private Integer orden;
    private Long padreId;
    private List<MenuOpcionDTO> hijos = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }
    public String getRuta() { return ruta; }
    public void setRuta(String ruta) { this.ruta = ruta; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
    public Long getPadreId() { return padreId; }
    public void setPadreId(Long padreId) { this.padreId = padreId; }
    public List<MenuOpcionDTO> getHijos() { return hijos; }
    public void setHijos(List<MenuOpcionDTO> hijos) { this.hijos = hijos; }
}
