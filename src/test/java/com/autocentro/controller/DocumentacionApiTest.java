package com.autocentro.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentacionApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void elDocumentoOpenApiDevuelveLosEndpointsDeLaApi() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String documento = resultado.getResponse().getContentAsString();

        assertTrue(documento.contains("/api/v1/reportes/{tipo}"));
        assertTrue(documento.contains("/ventas/contado"));
        assertTrue(documento.contains("/ventas/financiada"));
        assertTrue(documento.contains("/ventas/{ventaId}/cobros/tarjeta"));
        assertTrue(documento.contains("/ventas/{ventaId}/cobros/billetera"));
        assertTrue(documento.contains("/ventas/{ventaId}/cobros/mercadopago"));
        assertTrue(documento.contains("/clientes/{id}"));
        assertTrue(documento.contains("/clientes/{id}/estado-cuenta"));
        assertTrue(documento.contains("/webhooks/mercadopago"));
    }

    @Test
    void elDocumentoOpenApiAgrupaLosEndpointsPorTags() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        String documento = resultado.getResponse().getContentAsString();

        assertTrue(documento.contains("\"Reportes\""));
        assertTrue(documento.contains("\"Clientes\""));
        assertTrue(documento.contains("\"Ventas\""));
        assertTrue(documento.contains("\"Cobros\""));
        assertTrue(documento.contains("\"Webhooks\""));
    }

    @Test
    void swaggerUiEstaDisponible() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void swaggerUiRedirigeALaInterfaz() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }
}
