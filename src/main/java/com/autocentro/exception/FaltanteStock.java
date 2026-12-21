package com.autocentro.exception;

import java.io.Serializable;

public class FaltanteStock implements Serializable {

    private static final long serialVersionUID = 1L;

    private String producto;
    private int disponible;
    private int solicitado;

    public FaltanteStock(String producto, int disponible, int solicitado) {
        this.producto = producto;
        this.disponible = disponible;
        this.solicitado = solicitado;
    }

    public String getProducto() {
        return producto;
    }

    public int getDisponible() {
        return disponible;
    }

    public int getSolicitado() {
        return solicitado;
    }

    public int getFaltante() {
        return solicitado - disponible;
    }

    public String getMensaje() {
        return "Stock insuficiente de " + producto + ": disponible=" + disponible
                + ", solicitado=" + solicitado + ", faltan=" + getFaltante();
    }
}