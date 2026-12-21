package com.autocentro.reporte.generador;

import com.autocentro.reporte.EstilosReporte;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.util.CellRangeAddress;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class GeneradorExcel implements GeneradorReporte {

    private static final int ANCHO_COLUMNA = 20 * 256;
    private static final int MAXIMO_NOMBRE_HOJA = 31;

    @Override
    public byte[] generar(ReporteDocumento documento) {
        if (documento == null) {
            throw new IllegalArgumentException("El documento del reporte es obligatorio");
        }
        EstilosReporte estilos = EstilosReporte.INSTANCIA;
        try (HSSFWorkbook libro = new HSSFWorkbook();
             ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            HSSFSheet hoja = libro.createSheet(nombreHoja(documento));
            EstilosHoja formato = new EstilosHoja(
                    crearEstiloTitulo(libro, estilos),
                    crearEstiloSubtitulo(libro, estilos),
                    crearEstiloEncabezado(libro, estilos),
                    crearEstiloTexto(libro, estilos));
            int columnas = Math.max(1, documento.getColumnas().size());

            int fila = escribirCabecera(hoja, documento, formato, columnas);
            fila++;
            escribirCuerpo(hoja, documento, formato, fila);

            for (int columna = 0; columna < columnas; columna++) {
                hoja.setColumnWidth(columna, ANCHO_COLUMNA);
            }

            libro.write(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo generar el Excel", e);
        }
    }

    private int escribirCabecera(HSSFSheet hoja, ReporteDocumento documento, EstilosHoja formato, int columnas) {
        int fila = 0;
        escribirCelda(hoja.createRow(fila++), 0,
                EstilosReporte.INSTANCIA.getNombreEmpresa(), formato.subtitulo());

        escribirCelda(hoja.createRow(fila++), 0, texto(documento.getTitulo()), formato.titulo());
        combinar(hoja, fila - 1, columnas);

        if (!esVacio(documento.getSubtitulo())) {
            escribirCelda(hoja.createRow(fila++), 0, documento.getSubtitulo(), formato.subtitulo());
            combinar(hoja, fila - 1, columnas);
        }

        for (String linea : documento.getResumen()) {
            escribirCelda(hoja.createRow(fila++), 0, texto(linea), formato.texto());
            combinar(hoja, fila - 1, columnas);
        }
        return fila;
    }

    private void escribirCuerpo(HSSFSheet hoja, ReporteDocumento documento, EstilosHoja formato, int primeraFila) {
        if (documento.getColumnas().isEmpty()) {
            escribirCelda(hoja.createRow(primeraFila), 0,
                    "Sin datos para el periodo seleccionado", formato.texto());
            return;
        }

        int fila = primeraFila;
        int cantidadColumnas = documento.getColumnas().size();

        HSSFRow filaEncabezado = hoja.createRow(fila++);
        for (int columna = 0; columna < cantidadColumnas; columna++) {
            escribirCelda(filaEncabezado, columna,
                    texto(documento.getColumnas().get(columna)), formato.encabezado());
        }

        for (List<String> datos : documento.getFilas()) {
            HSSFRow filaDatos = hoja.createRow(fila++);
            for (int columna = 0; columna < cantidadColumnas; columna++) {
                String valor = columna < datos.size() ? datos.get(columna) : "";
                escribirCelda(filaDatos, columna, texto(valor), formato.texto());
            }
        }
    }

    private void escribirCelda(HSSFRow fila, int columna, String valor, HSSFCellStyle estilo) {
        HSSFCell celda = fila.createCell(columna);
        celda.setCellValue(valor);
        celda.setCellStyle(estilo);
    }

    private record EstilosHoja(HSSFCellStyle titulo, HSSFCellStyle subtitulo,
                               HSSFCellStyle encabezado, HSSFCellStyle texto) {
    }

    private void combinar(HSSFSheet hoja, int fila, int columnas) {
        if (columnas > 1) {
            hoja.addMergedRegion(new CellRangeAddress(fila, fila, 0, columnas - 1));
        }
    }

    private HSSFCellStyle crearEstiloTitulo(HSSFWorkbook libro, EstilosReporte estilos) {
        HSSFCellStyle estilo = libro.createCellStyle();
        HSSFFont fuente = libro.createFont();
        fuente.setBold(true);
        fuente.setFontHeightInPoints((short) 14);
        fuente.setFontName(estilos.getFuenteBase());
        fuente.setColor(color(libro, estilos.getColorPrimario()).getIndex());
        estilo.setFont(fuente);
        return estilo;
    }

    private HSSFCellStyle crearEstiloSubtitulo(HSSFWorkbook libro, EstilosReporte estilos) {
        HSSFCellStyle estilo = libro.createCellStyle();
        HSSFFont fuente = libro.createFont();
        fuente.setFontHeightInPoints((short) 10);
        fuente.setFontName(estilos.getFuenteBase());
        fuente.setColor(color(libro, estilos.getColorPrimario()).getIndex());
        estilo.setFont(fuente);
        return estilo;
    }

    private HSSFCellStyle crearEstiloEncabezado(HSSFWorkbook libro, EstilosReporte estilos) {
        HSSFCellStyle estilo = libro.createCellStyle();
        HSSFFont fuente = libro.createFont();
        fuente.setBold(true);
        fuente.setFontHeightInPoints((short) 9);
        fuente.setFontName(estilos.getFuenteBase());
        fuente.setColor(color(libro, estilos.getColorPrimario()).getIndex());
        estilo.setFont(fuente);
        estilo.setFillForegroundColor(color(libro, estilos.getColorSecundario()).getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setBorderBottom(BorderStyle.THIN);
        return estilo;
    }

    private HSSFCellStyle crearEstiloTexto(HSSFWorkbook libro, EstilosReporte estilos) {
        HSSFCellStyle estilo = libro.createCellStyle();
        HSSFFont fuente = libro.createFont();
        fuente.setFontHeightInPoints((short) 9);
        fuente.setFontName(estilos.getFuenteBase());
        estilo.setFont(fuente);
        return estilo;
    }

    private HSSFColor color(HSSFWorkbook libro, Color color) {
        HSSFPalette paleta = libro.getCustomPalette();
        return paleta.findSimilarColor(color.getRed(), color.getGreen(), color.getBlue());
    }

    private String nombreHoja(ReporteDocumento documento) {
        String nombre = documento.getNombreHoja();
        if (esVacio(nombre)) {
            nombre = documento.getTitulo();
        }
        if (esVacio(nombre)) {
            return "Reporte";
        }
        String limpio = nombre.replaceAll("[\\\\/?*\\[\\]:]", " ").trim();
        if (limpio.length() > MAXIMO_NOMBRE_HOJA) {
            limpio = limpio.substring(0, MAXIMO_NOMBRE_HOJA);
        }
        return limpio.isBlank() ? "Reporte" : limpio;
    }

    private static boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    @Override
    public String getContentType() {
        return "application/vnd.ms-excel";
    }

    @Override
    public String getExtension() {
        return "xls";
    }
}