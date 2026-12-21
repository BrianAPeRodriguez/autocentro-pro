package com.autocentro.dto.response;

import java.util.UUID;

public class CategoriaResponse {

    private UUID id;
    private String nombre;

    public CategoriaResponse() {

        // Constructor vacio: lo usa el framework para deserializar la respuesta.

    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}