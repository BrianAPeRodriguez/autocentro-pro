package com.autocentro.reporte;

import com.autocentro.entity.Dinero;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.TipoVenta;
import com.autocentro.reporte.datos.FilaVenta;
import com.autocentro.reporte.datos.ReporteVentasDatos;
import com.autocentro.reporte.datos.ReporteVentasService;
import com.autocentro.reporte.dto.ReporteDocumento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReporteVentasTest {

    @Test
    void armaElDocumentoConResumenColumnasYFilas() {
        LocalDate desde = LocalDate.of(2026, 11, 1);
        LocalDate hasta = LocalDate.of(2026, 11, 30);
        FilaVenta fila = new FilaVenta("V-1", LocalDateTime.of(2026, 11, 5, 10, 30), "Ana Gomez",
                TipoVenta.CONTADO, EstadoVenta.CERRADA,
                Dinero.de("1000"), Dinero.de("100"), Dinero.cero(), Dinero.de("900"));
        ReporteVentasService servicio = mock(ReporteVentasService.class);
        when(servicio.generar(desde, hasta)).thenReturn(new ReporteVentasDatos(
                desde, hasta, List.of(fila),
                Dinero.de("1000"), Dinero.de("100"), Dinero.cero(), Dinero.de("900")));

        ReporteVentas reporte = new ReporteVentas(servicio);
        ReporteDocumento documento = reporte.generar(desde, hasta);

        assertEquals(TipoReporte.VENTAS, reporte.getTipo());
        assertEquals(9, documento.getColumnas().size());
        assertEquals(1, documento.getFilas().size());

        List<String> celdas = documento.getFilas().get(0);
        assertEquals(documento.getColumnas().size(), celdas.size());
        assertEquals("V-1", celdas.get(0));
        assertEquals("05/11/2026 10:30", celdas.get(1));
        assertEquals("Contado", celdas.get(3));
        assertEquals("Cerrada", celdas.get(4));
        assertEquals("$ 900,00", celdas.get(8));
        assertTrue(documento.getResumen().stream().anyMatch(l -> l.contains("$ 900,00")));
    }
}