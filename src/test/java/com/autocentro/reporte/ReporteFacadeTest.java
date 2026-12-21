package com.autocentro.reporte;

import com.autocentro.reporte.dto.ArchivoReporte;
import com.autocentro.reporte.dto.ReporteDocumento;
import com.autocentro.reporte.fabrica.FabricaExcel;
import com.autocentro.reporte.fabrica.FabricaPdf;
import com.autocentro.reporte.fabrica.FabricaReportes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReporteFacadeTest {

    private ReporteFacade facade;
    private final LocalDate desde = LocalDate.of(2026, 11, 1);
    private final LocalDate hasta = LocalDate.of(2026, 11, 30);

    @BeforeEach
    void setUp() {
        List<FabricaReportes> fabricas = List.of(new FabricaPdf(), new FabricaExcel());
        facade = new ReporteFacade(List.of(new ReporteDemoDatos(), datosDeVentas()), fabricas);
    }

    @Test
    void generaPdfDeDemostracionConNombreYContentType() {
        ArchivoReporte archivo = facade.generar(TipoReporte.DEMO, FormatoReporte.PDF, null, null);

        assertEquals("application/pdf", archivo.getContentType());
        assertTrue(archivo.getNombreArchivo().matches("reporte-demo-\\d{4}-\\d{2}-\\d{2}\\.pdf"));
        assertEquals("%PDF", new String(archivo.getContenido(), 0, 4, StandardCharsets.US_ASCII));
    }

    @Test
    void generaExcelDeDemostracionConExtensionXls() {
        ArchivoReporte archivo = facade.generar(TipoReporte.DEMO, FormatoReporte.EXCEL, null, null);

        assertEquals("application/vnd.ms-excel", archivo.getContentType());
        assertTrue(archivo.getNombreArchivo().endsWith(".xls"));
        assertEquals((byte) 0xD0, archivo.getContenido()[0]);
    }

    @Test
    void usaElRangoDeFechasEnElNombreDelArchivo() {
        ArchivoReporte archivo = facade.generar(TipoReporte.VENTAS, FormatoReporte.PDF, desde, hasta);

        assertEquals("reporte-ventas-2026-11-01_2026-11-30.pdf", archivo.getNombreArchivo());
    }

    @Test
    void exigeFechasParaLosReportesConRango() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.generar(TipoReporte.VENTAS, FormatoReporte.PDF, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.generar(TipoReporte.VENTAS, FormatoReporte.PDF, desde, null));
    }

    @Test
    void rechazaUnRangoDeFechasInvertido() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> facade.generar(TipoReporte.VENTAS, FormatoReporte.PDF, hasta, desde));
        assertTrue(error.getMessage().contains("posterior"));
    }

    @Test
    void rechazaUnReporteSinImplementacion() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> facade.generar(TipoReporte.COBROS, FormatoReporte.PDF, desde, hasta));
        assertTrue(error.getMessage().contains("no esta disponible"));
    }

    @Test
    void rechazaTipoYFormatoNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> facade.generar(null, FormatoReporte.PDF, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> facade.generar(TipoReporte.DEMO, null, null, null));
    }

    private ReporteDatos datosDeVentas() {
        return new ReporteDatos() {
            @Override
            public TipoReporte getTipo() {
                return TipoReporte.VENTAS;
            }

            @Override
            public ReporteDocumento generar(LocalDate desde, LocalDate hasta) {
                return new ReporteDocumento("Ventas", "Periodo", List.of(), List.of("Total"), List.of(List.of("0")), "Ventas");
            }
        };
    }
}
