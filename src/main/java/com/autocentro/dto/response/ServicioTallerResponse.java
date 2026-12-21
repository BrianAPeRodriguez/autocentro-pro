package com.autocentro.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public class ServicioTallerResponse {

    private UUID id;
    private String codigoReferencia;
    private String nombre;
    private String descripcion;
    private BigDecimal precioBase;
    private int duracionMinutos;
    private boolean requiereEquipoEspecial;

    public ServicioTallerResponse() {

        // Constructor vacio: lo usa el framework para deserializar la respuesta.

    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCodigoReferencia() {
        return codigoReferencia;
    }

    public void setCodigoReferencia(String codigoReferencia) {
        this.codigoReferencia = codigoReferencia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public boolean isRequiereEquipoEspecial() {
        return requiereEquipoEspecial;
    }

    public void setRequiereEquipoEspecial(boolean requiereEquipoEspecial) {
        this.requiereEquipoEspecial = requiereEquipoEspecial;
    }
}