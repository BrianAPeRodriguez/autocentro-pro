package com.autocentro.reporte;

import java.util.Locale;

public enum FormatoReporte {

    PDF("pdf", "application/pdf", "pdf"),
    EXCEL("xls", "application/vnd.ms-excel", "xls");

    private final String codigo;
    private final String contentType;
    private final String extension;

    FormatoReporte(String codigo, String contentType, String extension) {
        this.codigo = codigo;
        this.contentType = contentType;
        this.extension = extension;
    }

    public static FormatoReporte desde(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El formato es obligatorio. Usar pdf o excel");
        }
        String limpio = valor.trim().toLowerCase(Locale.ROOT);
        return switch (limpio) {
            case "pdf" -> PDF;
            case "excel", "xls", "xlsx" -> EXCEL;
            default -> throw new IllegalArgumentException(
                    "Formato no soportado: " + valor + ". Usar pdf o excel");
        };
    }

    public String getCodigo() {
        return codigo;
    }

    public String getContentType() {
        return contentType;
    }

    public String getExtension() {
        return extension;
    }
}
