package com.autocentro.reporte;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TipoReporteTest {

    @Test
    void reconoceTodosLosTiposSinImportarMayusculas() {
        assertEquals(TipoReporte.VENTAS, TipoReporte.desde("ventas"));
        assertEquals(TipoReporte.MORA, TipoReporte.desde("MORA"));
        assertEquals(TipoReporte.ROTACION, TipoReporte.desde("Rotacion"));
        assertEquals(TipoReporte.COBROS, TipoReporte.desde("cobros"));
        assertEquals(TipoReporte.DEMO, TipoReporte.desde("demo"));
    }

    @Test
    void rechazaTiposVaciosODesconocidos() {
        assertThrows(IllegalArgumentException.class, () -> TipoReporte.desde(null));
        assertThrows(IllegalArgumentException.class, () -> TipoReporte.desde(" "));
        assertThrows(IllegalArgumentException.class, () -> TipoReporte.desde("stock"));
    }

    @Test
    void indicaQueReportesRequierenRangoDeFechas() {
        assertTrue(TipoReporte.VENTAS.requiereRangoDeFechas());
        assertTrue(TipoReporte.ROTACION.requiereRangoDeFechas());
        assertTrue(TipoReporte.COBROS.requiereRangoDeFechas());
        assertFalse(TipoReporte.MORA.requiereRangoDeFechas());
        assertFalse(TipoReporte.DEMO.requiereRangoDeFechas());
    }
}
