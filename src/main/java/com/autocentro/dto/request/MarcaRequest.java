package com.autocentro.dto.request;

public class MarcaRequest {

    private String nombre;

    public MarcaRequest() {
    }

    public MarcaRequest(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}