package com.autocentro.reporte.dto;

import java.util.ArrayList;
import java.util.List;

public class ReporteDocumento {

    private String titulo;
    private String subtitulo;
    private List<String> resumen;
    private List<String> columnas;
    private List<List<String>> filas;
    private String nombreHoja;

    public ReporteDocumento() {
        this.resumen = new ArrayList<>();
        this.columnas = new ArrayList<>();
        this.filas = new ArrayList<>();
    }

    public ReporteDocumento(String titulo, String subtitulo, List<String> resumen,
                            List<String> columnas, List<List<String>> filas, String nombreHoja) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.resumen = resumen == null ? new ArrayList<>() : new ArrayList<>(resumen);
        this.columnas = columnas == null ? new ArrayList<>() : new ArrayList<>(columnas);
        this.filas = new ArrayList<>();
        if (filas != null) {
            for (List<String> fila : filas) {
                this.filas.add(fila == null ? new ArrayList<>() : new ArrayList<>(fila));
            }
        }
        this.nombreHoja = nombreHoja;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getSubtitulo() {
        return subtitulo;
    }

    public void setSubtitulo(String subtitulo) {
        this.subtitulo = subtitulo;
    }

    public List<String> getResumen() {
        return resumen;
    }

    public void setResumen(List<String> resumen) {
        this.resumen = resumen == null ? new ArrayList<>() : resumen;
    }

    public List<String> getColumnas() {
        return columnas;
    }

    public void setColumnas(List<String> columnas) {
        this.columnas = columnas == null ? new ArrayList<>() : columnas;
    }

    public List<List<String>> getFilas() {
        return filas;
    }

    public void setFilas(List<List<String>> filas) {
        this.filas = filas == null ? new ArrayList<>() : filas;
    }

    public String getNombreHoja() {
        return nombreHoja;
    }

    public void setNombreHoja(String nombreHoja) {
        this.nombreHoja = nombreHoja;
    }
}
