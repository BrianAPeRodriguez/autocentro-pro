package com.autocentro.entity;

import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
public class ServicioTaller extends ItemComercializable {

    private int duracionMinutos;
    private boolean requiereEquipoEspecial;

    public ServicioTaller() {
    }

    public ServicioTaller(String codigoReferencia, String nombre, String descripcion, BigDecimal precioBase,
                          int duracionMinutos, boolean requiereEquipoEspecial) {
        super(codigoReferencia, nombre, descripcion, precioBase);
        this.duracionMinutos = duracionMinutos;
        this.requiereEquipoEspecial = requiereEquipoEspecial;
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