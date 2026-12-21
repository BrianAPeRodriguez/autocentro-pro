package com.autocentro.dto.request;

import com.autocentro.entity.TipoCliente;

public class ClienteRequest {

    private String dniCuit;
    private String nombre;
    private String apellidoRazonSocial;
    private String telefono;
    private String email;
    private String direccion;
    private TipoCliente tipoCliente;
    private Boolean habilitado;

    public ClienteRequest() {
    }

    public ClienteRequest(String dniCuit, String nombre, String apellidoRazonSocial,
                          String telefono, String email, String direccion, TipoCliente tipoCliente) {
        this.dniCuit = dniCuit;
        this.nombre = nombre;
        this.apellidoRazonSocial = apellidoRazonSocial;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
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

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(TipoCliente tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public Boolean getHabilitado() {
        return habilitado;
    }

    public void setHabilitado(Boolean habilitado) {
        this.habilitado = habilitado;
    }
}