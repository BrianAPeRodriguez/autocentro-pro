package com.autocentro.dto.response;

import com.autocentro.entity.ZonaHoraria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class ErrorResponse {

    private String mensaje;
    private List<String> detalles = new ArrayList<>();
    private LocalDateTime fecha;

    public ErrorResponse() {
        this.fecha = ZonaHoraria.ahora();
    }

    public ErrorResponse(String mensaje) {
        this();
        this.mensaje = mensaje;
    }

    public ErrorResponse(String mensaje, List<String> detalles) {
        this(mensaje);
        this.detalles = detalles;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public List<String> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<String> detalles) {
        this.detalles = detalles;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}