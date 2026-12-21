package com.autocentro.reporte.generador;

import com.autocentro.reporte.dto.ReporteDocumento;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneradorPdfTest {

    private final GeneradorPdf generador = new GeneradorPdf();

    @Test
    void generaUnPdfValidoConTituloYTabla() throws Exception {
        byte[] pdf = generador.generar(documentoDePrueba());

        assertTrue(pdf.length > 0);
        String encabezado = new String(pdf, 0, 4, StandardCharsets.US_ASCII);
        assertEquals("%PDF", encabezado);

        try (PdfReader reader = new PdfReader(pdf)) {
            assertTrue(reader.getNumberOfPages() >= 1);
            String texto = new PdfTextExtractor(reader).getTextFromPage(1);
            assertTrue(texto.contains("Reporte de prueba"));
            assertTrue(texto.contains("Concepto"));
        }
    }

    @Test
    void generaPdfVacioCuandoNoHayColumnas() {
        ReporteDocumento documento = new ReporteDocumento(
                "Reporte sin datos", null, List.of(), List.of(), List.of(), "Vacio");

        byte[] pdf = generador.generar(documento);

        assertEquals("%PDF", new String(pdf, 0, 4, StandardCharsets.US_ASCII));
    }

    @Test
    void rechazaDocumentoNulo() {
        assertThrows(IllegalArgumentException.class, () -> generador.generar(null));
    }

    @Test
    void exponeContentTypeYExtension() {
        assertEquals("application/pdf", generador.getContentType());
        assertEquals("pdf", generador.getExtension());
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
