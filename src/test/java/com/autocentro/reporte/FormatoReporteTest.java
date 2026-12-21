package com.autocentro.reporte;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormatoReporteTest {

    @Test
    void reconoceElFormatoPdfSinImportarMayusculas() {
        assertEquals(FormatoReporte.PDF, FormatoReporte.desde("pdf"));
        assertEquals(FormatoReporte.PDF, FormatoReporte.desde("PDF"));
        assertEquals(FormatoReporte.PDF, FormatoReporte.desde("  pdf  "));
    }

    @Test
    void reconoceLosAliasDeExcel() {
        assertEquals(FormatoReporte.EXCEL, FormatoReporte.desde("excel"));
        assertEquals(FormatoReporte.EXCEL, FormatoReporte.desde("xls"));
        assertEquals(FormatoReporte.EXCEL, FormatoReporte.desde("xlsx"));
        assertEquals(FormatoReporte.EXCEL, FormatoReporte.desde("EXCEL"));
    }

    @Test
    void rechazaFormatosVaciosODesconocidos() {
        assertThrows(IllegalArgumentException.class, () -> FormatoReporte.desde(null));
        assertThrows(IllegalArgumentException.class, () -> FormatoReporte.desde("   "));
        assertThrows(IllegalArgumentException.class, () -> FormatoReporte.desde("word"));
    }

    @Test
    void exponeContentTypeYExtension() {
        assertEquals("application/pdf", FormatoReporte.PDF.getContentType());
        assertEquals("pdf", FormatoReporte.PDF.getExtension());
        assertEquals("application/vnd.ms-excel", FormatoReporte.EXCEL.getContentType());
        assertEquals("xls", FormatoReporte.EXCEL.getExtension());
    }
}
