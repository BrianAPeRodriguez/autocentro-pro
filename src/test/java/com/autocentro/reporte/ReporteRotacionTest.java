package com.autocentro.reporte;

import com.autocentro.entity.Dinero;
import com.autocentro.reporte.datos.FilaRotacion;
import com.autocentro.reporte.datos.ReporteRotacionDatos;
import com.autocentro.reporte.datos.ReporteRotacionService;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReporteRotacionTest {

    private static final LocalDate DESDE = LocalDate.of(2026, 11, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 11, 30);

    @Test
    void armaElDocumentoConResumenColumnasYFilas() {
        FilaRotacion producto = new FilaRotacion("Filtro de aceite", "Producto", 5L,
                Dinero.de("500"), "10");
        FilaRotacion servicio = new FilaRotacion("Alineado", "Servicio", 1L,
                Dinero.de("200"), "-");

        ReporteRotacionService servicioReporte = mock(ReporteRotacionService.class);
        when(servicioReporte.generar(DESDE, HASTA)).thenReturn(new ReporteRotacionDatos(
                DESDE, HASTA, List.of(producto, servicio), 6L, Dinero.de("700")));

        ReporteRotacion reporte = new ReporteRotacion(servicioReporte);
        ReporteDocumento documento = reporte.generar(DESDE, HASTA);

        assertEquals(TipoReporte.ROTACION, reporte.getTipo());
        assertEquals(5, documento.getColumnas().size());
        assertEquals(2, documento.getFilas().size());

        List<String> celdas = documento.getFilas().get(0);
        assertEquals(documento.getColumnas().size(), celdas.size());
        assertEquals("Filtro de aceite", celdas.get(0));
        assertEquals("Producto", celdas.get(1));
        assertEquals("5", celdas.get(2));
        assertEquals("$ 500,00", celdas.get(3));
        assertEquals("10", celdas.get(4));

        List<String> celdasServicio = documento.getFilas().get(1);
        assertEquals("Servicio", celdasServicio.get(1));
        assertEquals("-", celdasServicio.get(4));

        assertTrue(documento.getResumen().stream().anyMatch(l -> l.contains("Mas vendido: Filtro de aceite")));
        assertTrue(documento.getResumen().stream().anyMatch(l -> l.contains("Menos vendido: Alineado")));
        assertTrue(documento.getResumen().stream().anyMatch(l -> l.contains("$ 700,00")));
    }

    @Test
    void sinMovimientosGeneraDocumentoSinFilasYSinMasNiMenosVendido() {
        ReporteRotacionService servicioReporte = mock(ReporteRotacionService.class);
        when(servicioReporte.generar(DESDE, HASTA)).thenReturn(new ReporteRotacionDatos(
                DESDE, HASTA, List.of(), 0L, Dinero.cero()));

        ReporteRotacion reporte = new ReporteRotacion(servicioReporte);
        ReporteDocumento documento = reporte.generar(DESDE, HASTA);

        assertTrue(documento.getFilas().isEmpty());
        assertTrue(documento.getResumen().stream().anyMatch(l -> l.contains("Items con movimiento: 0")));
        assertFalse(documento.getResumen().stream().anyMatch(l -> l.contains("Mas vendido")));
        assertFalse(documento.getResumen().stream().anyMatch(l -> l.contains("Menos vendido")));
    }
}
