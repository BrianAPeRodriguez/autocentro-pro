package com.autocentro.reporte;

import com.autocentro.entity.Dinero;
import com.autocentro.reporte.datos.FilaMora;
import com.autocentro.reporte.datos.ReporteMoraDatos;
import com.autocentro.reporte.datos.ReporteMoraService;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReporteMoraTest {

    @Test
    void armaElDocumentoConLasCuotasEnMora() {
        FilaMora fila = new FilaMora("Luis Perez", "V-9", 2, LocalDate.of(2026, 10, 20), 10,
                Dinero.de("100"), Dinero.de("1.50"), Dinero.de("101.50"));
        ReporteMoraService servicio = mock(ReporteMoraService.class);
        when(servicio.generar()).thenReturn(new ReporteMoraDatos(
                LocalDate.of(2026, 10, 30), new BigDecimal("0.15"), List.of(fila),
                Dinero.de("100"), Dinero.de("1.50"), Dinero.de("101.50")));

        ReporteMora reporte = new ReporteMora(servicio);
        ReporteDocumento documento = reporte.generar(null, null);

        assertEquals(TipoReporte.MORA, reporte.getTipo());
        assertEquals(8, documento.getColumnas().size());
        assertEquals(1, documento.getFilas().size());

        List<String> celdas = documento.getFilas().get(0);
        assertEquals("Luis Perez", celdas.get(0));
        assertEquals("2", celdas.get(2));
        assertEquals("20/10/2026", celdas.get(3));
        assertEquals("10", celdas.get(4));
        assertEquals("$ 101,50", celdas.get(7));
        assertTrue(documento.getResumen().stream().anyMatch(l -> l.contains("0.15 % diario")));
    }
}