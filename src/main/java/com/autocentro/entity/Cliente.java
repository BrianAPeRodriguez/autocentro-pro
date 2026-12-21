package com.autocentro.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCliente tipoCliente;

    @Column(unique = true, length = 15)
    private String dniCuit;

    @Column(length = 150)
    private String nombre;

    @Column(name = "apellido_razon_social", length = 150)
    private String apellidoRazonSocial;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String telefono;

    @Column(length = 200)
    private String direccion;

    private Boolean habilitado = Boolean.TRUE;

    public Cliente() {
    }

    public Cliente(String dniCuit, String nombre, String apellidoRazonSocial,
                   String telefono, String email, String direccion, TipoCliente tipoCliente) {
        this.dniCuit = dniCuit;
        this.nombre = nombre;
        this.apellidoRazonSocial = apellidoRazonSocial;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.tipoCliente = tipoCliente;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public String getDniCuit() {
        return dniCuit;
    }

    public void setDniCuit(String dniCuit) {
        this.dniCuit = dniCuit;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoRazonSocial() {
        return apellidoRazonSocial;
    }

    public void setApellidoRazonSocial(String apellidoRazonSocial) {
        this.apellidoRazonSocial = apellidoRazonSocial;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public boolean isHabilitado() {
        return !Boolean.FALSE.equals(habilitado);
    }

    public void setHabilitado(Boolean habilitado) {
        this.habilitado = habilitado;
    }
}
