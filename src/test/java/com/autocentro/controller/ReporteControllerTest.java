package com.autocentro.controller;

import com.autocentro.reporte.FormatoReporte;
import com.autocentro.reporte.ReporteFacade;
import com.autocentro.reporte.TipoReporte;
import com.autocentro.reporte.dto.ArchivoReporte;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReporteControllerTest {

    private ReporteFacade reporteFacade;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        reporteFacade = mock(ReporteFacade.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new ReporteController(reporteFacade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void devuelveElPdfConSusCabeceras() throws Exception {
        byte[] contenido = "%PDF-1.4 contenido".getBytes(StandardCharsets.US_ASCII);
        when(reporteFacade.generar(eq(TipoReporte.DEMO), eq(FormatoReporte.PDF), any(), any()))
                .thenReturn(new ArchivoReporte(contenido, "reporte-demo-2026-11-09.pdf", "application/pdf"));

        mockMvc.perform(get("/api/v1/reportes/demo").param("formato", "pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andExpect(header().string("Content-Disposition", containsString("reporte-demo-2026-11-09.pdf")))
                .andExpect(content().bytes(contenido));
    }

    @Test
    void devuelveElExcelConSusCabeceras() throws Exception {
        byte[] contenido = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0};
        when(reporteFacade.generar(eq(TipoReporte.DEMO), eq(FormatoReporte.EXCEL), any(), any()))
                .thenReturn(new ArchivoReporte(contenido, "reporte-demo-2026-11-09.xls", "application/vnd.ms-excel"));

        mockMvc.perform(get("/api/v1/reportes/demo").param("formato", "excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"))
                .andExpect(content().bytes(contenido));
    }

    @Test
    void devuelve400SiElTipoNoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/stock").param("formato", "pdf"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("Tipo de reporte no soportado")));
    }

    @Test
    void devuelve400SiElFormatoNoEsValido() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/demo").param("formato", "word"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("Formato no soportado")));
    }

    @Test
    void devuelve400SiFaltaElFormato() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/demo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("Falta el parametro 'formato'")));
    }

    @Test
    void devuelve400SiElFacadeRechazaElRangoDeFechas() throws Exception {
        when(reporteFacade.generar(TipoReporte.VENTAS, FormatoReporte.PDF,
                LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .thenThrow(new IllegalArgumentException(
                        "La fecha 'desde' no puede ser posterior a la fecha 'hasta'"));

        mockMvc.perform(get("/api/v1/reportes/ventas")
                        .param("formato", "pdf")
                        .param("desde", "2026-11-30")
                        .param("hasta", "2026-11-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("posterior")));
    }
}
