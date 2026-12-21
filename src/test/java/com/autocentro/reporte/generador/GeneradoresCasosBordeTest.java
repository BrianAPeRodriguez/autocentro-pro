package com.autocentro.reporte.generador;

import com.autocentro.reporte.dto.ReporteDocumento;
import com.lowagie.text.pdf.PdfReader;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneradoresCasosBordeTest {

    private static final Pattern PATRON_CARACTERES_INVALIDOS = Pattern.compile("[\\\\/?*\\[\\]:]");

    private final GeneradorExcel excel = new GeneradorExcel();
    private final GeneradorPdf pdf = new GeneradorPdf();

    @Test
    void excelLimpiaYRecortaElNombreDeLaHoja() throws Exception {
        String nombre = "Ventas/2026: [resumen]? con un nombre demasiado largo para Excel";
        ReporteDocumento documento = new ReporteDocumento(
                "Titulo", null, List.of(), List.of("A"), List.of(List.of("1")), nombre);

        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(excel.generar(documento)))) {
            String hoja = libro.getSheetName(0);
            assertTrue(hoja.length() <= 31);
            assertFalse(PATRON_CARACTERES_INVALIDOS.matcher(hoja).find());
        }
    }

    @Test
    void excelCompletaConVaciosLasFilasConMenosCeldasQueColumnas() throws Exception {
        ReporteDocumento documento = new ReporteDocumento(
                "Titulo", null, List.of(), List.of("A", "B", "C"), List.of(List.of("1")), "Hoja");

        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(excel.generar(documento)))) {
            HSSFSheet hoja = libro.getSheetAt(0);
            assertEquals("1", hoja.getRow(4).getCell(0).getStringCellValue());
            assertEquals("", hoja.getRow(4).getCell(2).getStringCellValue());
        }
    }

    @Test
    void excelGeneraTodasLasFilasCuandoHayMuchosDatos() throws Exception {
        ReporteDocumento documento = new ReporteDocumento(
                "Titulo", null, List.of(), List.of("A", "B"), filas(1000, 2), "Hoja");

        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(excel.generar(documento)))) {
            assertEquals(1003, libro.getSheetAt(0).getLastRowNum());
        }
    }

    @Test
    void pdfOcupaVariasPaginasCuandoHayMuchosDatos() throws Exception {
        ReporteDocumento documento = new ReporteDocumento(
                "Titulo", null, List.of(), List.of("A", "B", "C"), filas(300, 3), "Hoja");

        try (PdfReader lector = new PdfReader(pdf.generar(documento))) {
            assertTrue(lector.getNumberOfPages() > 1);
        }
    }

    @Test
    void ambosGeneradoresAceptanCeldasNulas() {
        List<String> filaConNulo = Arrays.asList("x", null);
        ReporteDocumento documento = new ReporteDocumento(
                "Titulo", null, List.of(), List.of("A", "B"), List.of(filaConNulo), "Hoja");

        assertTrue(excel.generar(documento).length > 0);
        assertTrue(pdf.generar(documento).length > 0);
    }

    private List<List<String>> filas(int cantidad, int columnas) {
        List<List<String>> filas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            List<String> fila = new ArrayList<>();
            for (int c = 0; c < columnas; c++) {
                fila.add("dato " + i + "-" + c);
            }
            filas.add(fila);
        }
        return filas;
    }
}