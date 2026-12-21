package com.autocentro.reporte.generador;

import com.autocentro.reporte.dto.ReporteDocumento;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneradorExcelTest {

    private final GeneradorExcel generador = new GeneradorExcel();

    @Test
    void generaUnExcelValidoConTituloYEncabezados() throws Exception {
        byte[] excel = generador.generar(documentoDePrueba());

        assertTrue(excel.length > 0);
        byte[] firmaOle = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};
        for (int i = 0; i < firmaOle.length; i++) {
            assertEquals(firmaOle[i], excel[i]);
        }

        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(excel))) {
            Sheet hoja = libro.getSheet("Prueba");
            assertNotNull(hoja);
            assertEquals("Reporte de prueba", hoja.getRow(1).getCell(0).getStringCellValue());
            Row encabezado = hoja.getRow(5);
            assertEquals("Concepto", encabezado.getCell(0).getStringCellValue());
            assertEquals("Importe", encabezado.getCell(1).getStringCellValue());
            assertEquals("Ventas", hoja.getRow(6).getCell(0).getStringCellValue());
        }
    }

    @Test
    void usaReporteComoNombreDeHojaPorDefecto() throws Exception {
        ReporteDocumento documento = new ReporteDocumento(
                "Reporte sin datos", null, List.of(), List.of(), List.of(), null);

        byte[] excel = generador.generar(documento);

        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(excel))) {
            assertNotNull(libro.getSheet("Reporte sin datos"));
        }
    }

    @Test
    void rechazaDocumentoNulo() {
        assertThrows(IllegalArgumentException.class, () -> generador.generar(null));
    }

    @Test
    void exponeContentTypeYExtension() {
        assertEquals("application/vnd.ms-excel", generador.getContentType());
        assertEquals("xls", generador.getExtension());
    }

    private ReporteDocumento documentoDePrueba() {
        return new ReporteDocumento(
                "Reporte de prueba",
                "Periodo de ejemplo",
                List.of("Total: $ 100,00"),
                List.of("Concepto", "Importe"),
                List.of(List.of("Ventas", "$ 100,00")),
                "Prueba");
    }
}
