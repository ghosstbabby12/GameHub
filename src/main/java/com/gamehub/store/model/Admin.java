package com.gamehub.store.model;

import com.gamehub.store.entity.Persona;
import jakarta.persistence.*;

@Entity
@Table(name = "admins")
public class Admin extends Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    private String cargo;

    public Admin() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    @Override public String getTipoPersona() { return "ADMIN"; }
}
