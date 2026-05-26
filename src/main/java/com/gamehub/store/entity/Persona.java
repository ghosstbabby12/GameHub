package com.gamehub.store.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * ABSTRACCION: clase base para todas las personas.
 * @MappedSuperclass no genera tabla propia.
 */
@MappedSuperclass
public abstract class Persona {

    @Column(nullable = false)
    private String nombre;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** POLIMORFISMO: cada subclase define su propio tipo. */
    public abstract String getTipoPersona();
}
