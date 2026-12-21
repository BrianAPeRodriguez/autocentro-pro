package com.autocentro.reporte.fabrica;

import com.autocentro.reporte.FormatoReporte;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FabricaReportesTest {

    @Test
    void laFabricaPdfCreaUnGeneradorPdf() {
        FabricaPdf fabrica = new FabricaPdf();

        assertEquals(FormatoReporte.PDF, fabrica.getFormato());
        assertEquals("application/pdf", fabrica.crearGenerador().getContentType());
        assertEquals("pdf", fabrica.crearGenerador().getExtension());
    }

    @Test
    void laFabricaExcelCreaUnGeneradorExcel() {
        FabricaExcel fabrica = new FabricaExcel();

        assertEquals(FormatoReporte.EXCEL, fabrica.getFormato());
        assertEquals("application/vnd.ms-excel", fabrica.crearGenerador().getContentType());
        assertEquals("xls", fabrica.crearGenerador().getExtension());
    }
}
