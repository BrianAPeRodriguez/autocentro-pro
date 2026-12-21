package com.autocentro.reporte;

import java.util.Locale;

public enum TipoReporte {

    VENTAS("Ventas por periodo"),
    MORA("Cuotas en mora"),
    ROTACION("Rotacion de catalogo"),
    COBROS("Auditor de cobros"),
    DEMO("Reporte de demostracion");

    private final String etiqueta;

    TipoReporte(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public static TipoReporte desde(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El tipo de reporte es obligatorio");
        }
        String limpio = valor.trim().toLowerCase(Locale.ROOT);
        return switch (limpio) {
            case "ventas" -> VENTAS;
            case "mora" -> MORA;
            case "rotacion" -> ROTACION;
            case "cobros" -> COBROS;
            case "demo" -> DEMO;
            default -> throw new IllegalArgumentException("Tipo de reporte no soportado: " + valor);
        };
    }

    public boolean requiereRangoDeFechas() {
        return this == VENTAS || this == ROTACION || this == COBROS;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
