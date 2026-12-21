package com.autocentro.reporte;

import java.awt.Color;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public enum EstilosReporte {

    INSTANCIA;

    private static final String NOMBRE_EMPRESA = "Autocentro";
    private static final String COLOR_PRIMARIO = "#1F4E79";
    private static final String COLOR_SECUNDARIO = "#D9E2F3";
    private static final String FUENTE_BASE = "Helvetica";
    private static final float TAMANO_TITULO = 16f;
    private static final float TAMANO_SUBTITULO = 11f;
    private static final float TAMANO_TEXTO = 9f;
    private static final Locale LOCALE = Locale.of("es", "AR");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String formatearMoneda(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE));
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return "$ " + formato.format(valor == null ? BigDecimal.ZERO : valor);
    }

    public String formatearFecha(LocalDate fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    public String formatearFechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : FORMATO_FECHA_HORA.format(fecha);
    }

    public Color color(String hexadecimal) {
        if (hexadecimal == null || hexadecimal.length() != 7 || hexadecimal.charAt(0) != '#') {
            throw new IllegalArgumentException("Color hexadecimal invalido: " + hexadecimal);
        }
        return new Color(Integer.parseInt(hexadecimal.substring(1), 16));
    }

    public String getNombreEmpresa() {
        return NOMBRE_EMPRESA;
    }

    public Color getColorPrimario() {
        return color(COLOR_PRIMARIO);
    }

    public Color getColorSecundario() {
        return color(COLOR_SECUNDARIO);
    }

    public String getFuenteBase() {
        return FUENTE_BASE;
    }

    public float getTamanoTitulo() {
        return TAMANO_TITULO;
    }

    public float getTamanoSubtitulo() {
        return TAMANO_SUBTITULO;
    }

    public float getTamanoTexto() {
        return TAMANO_TEXTO;
    }
}
