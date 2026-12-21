package com.autocentro.reporte.dto;

public class ArchivoReporte {

    private final byte[] contenido;
    private final String nombreArchivo;
    private final String contentType;

    public ArchivoReporte(byte[] contenido, String nombreArchivo, String contentType) {
        this.contenido = contenido;
        this.nombreArchivo = nombreArchivo;
        this.contentType = contentType;
    }

    public byte[] getContenido() {
        return contenido;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public String getContentType() {
        return contentType;
    }
}
