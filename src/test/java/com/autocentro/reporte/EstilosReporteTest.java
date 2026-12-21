package com.autocentro.reporte;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EstilosReporteTest {

    private final EstilosReporte estilos = EstilosReporte.INSTANCIA;

    @Test
    void formateaMonedaEnFormatoArgentino() {
        assertEquals("$ 150.000,00", estilos.formatearMoneda(new BigDecimal("150000")));
        assertEquals("$ 0,00", estilos.formatearMoneda(null));
    }

    @Test
    void formateaFechasYFechasHora() {
        assertEquals("09/11/2026", estilos.formatearFecha(LocalDate.of(2026, 11, 9)));
        assertEquals("09/11/2026 14:30", estilos.formatearFechaHora(LocalDateTime.of(2026, 11, 9, 14, 30)));
        assertEquals("", estilos.formatearFecha(null));
        assertEquals("", estilos.formatearFechaHora(null));
    }

    @Test
    void construyeColoresDesdeHexadecimal() {
        assertEquals(0x1F4E79, estilos.getColorPrimario().getRGB() & 0xFFFFFF);
        assertEquals(0xD9E2F3, estilos.getColorSecundario().getRGB() & 0xFFFFFF);
    }

    @Test
    void rechazaColoresInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> estilos.color(null));
        assertThrows(IllegalArgumentException.class, () -> estilos.color("azul"));
        assertThrows(IllegalArgumentException.class, () -> estilos.color("#12345"));
    }
}
