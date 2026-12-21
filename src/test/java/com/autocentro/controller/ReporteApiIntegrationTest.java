package com.autocentro.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReporteApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void descargaElReporteDemoEnPdf() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/demo").param("formato", "pdf"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals("%PDF", new String(contenido, 0, 4));
    }

    @Test
    void descargaElReporteDemoEnExcel() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/demo").param("formato", "excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertTrue(contenido.length > 0);
        assertEquals((byte) 0xD0, contenido[0]);
        assertEquals((byte) 0xCF, contenido[1]);
    }

    @Test
    void informaQueUnReporteSinImplementacionNoEstaDisponible() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/cobros")
                        .param("formato", "pdf")
                        .param("desde", "2026-11-01")
                        .param("hasta", "2026-11-30"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("no esta disponible")));
    }

    @Test
    void descargaElReporteDeVentasEnPdf() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/ventas")
                        .param("formato", "pdf")
                        .param("desde", "2020-01-01")
                        .param("hasta", "2020-01-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals("%PDF", new String(contenido, 0, 4));
    }

    @Test
    void descargaElReporteDeVentasEnExcel() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/ventas")
                        .param("formato", "excel")
                        .param("desde", "2020-01-01")
                        .param("hasta", "2020-01-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals((byte) 0xD0, contenido[0]);
        assertEquals((byte) 0xCF, contenido[1]);
    }

    @Test
    void descargaElReporteDeMoraSinPedirFechas() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/mora").param("formato", "pdf"))
                .andExpect(status().isOk())
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals("%PDF", new String(contenido, 0, 4));
    }

    @Test
    void descargaElReporteDeMoraEnExcel() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/mora").param("formato", "excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals((byte) 0xD0, contenido[0]);
        assertEquals((byte) 0xCF, contenido[1]);
    }

    @Test
    void descargaElReporteDeRotacionEnPdf() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/rotacion")
                        .param("formato", "pdf")
                        .param("desde", "2019-01-01")
                        .param("hasta", "2019-01-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/pdf"))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals("%PDF", new String(contenido, 0, 4));
    }

    @Test
    void descargaElReporteDeRotacionEnExcel() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/api/v1/reportes/rotacion")
                        .param("formato", "excel")
                        .param("desde", "2019-01-01")
                        .param("hasta", "2019-01-31"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"))
                .andReturn();

        byte[] contenido = resultado.getResponse().getContentAsByteArray();
        assertEquals((byte) 0xD0, contenido[0]);
        assertEquals((byte) 0xCF, contenido[1]);
    }

    @Test
    void exigeElRangoDeFechasParaRotacion() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/rotacion").param("formato", "pdf"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("obligatorias")));
    }

    @Test
    void exigeElRangoDeFechasParaVentas() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/ventas").param("formato", "pdf"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("obligatorias")));
    }

    @Test
    void rechazaUnFormatoDesconocido() throws Exception {
        mockMvc.perform(get("/api/v1/reportes/demo").param("formato", "word"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value(containsString("Formato no soportado")));
    }
}