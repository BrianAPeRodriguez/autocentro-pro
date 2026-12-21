package com.autocentro.controller;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.autocentro.dto.request.VentaRequest;
import com.autocentro.exception.ClienteInhabilitadoException;
import com.autocentro.service.VentaService;


class VentaControllerClienteInhabilitadoTest {

    private VentaService ventaService;
    private MockMvc mockMvc;
    private String cuerpo;

    @BeforeEach
    void setUp() {
        ventaService = mock(VentaService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new VentaController(ventaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        cuerpo = """
                {
                  "clienteId": "%s",
                  "items": [ { "itemId": "%s", "cantidad": 1 } ]
                }
                """.formatted(UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void ventaContadoDeClienteInhabilitadoDevuelve422() throws Exception {
        when(ventaService.registrarVentaContado(any(VentaRequest.class)))
                .thenThrow(new ClienteInhabilitadoException("El cliente esta inhabilitado para operar"));

        mockMvc.perform(post("/ventas/contado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value("El cliente esta inhabilitado para operar"))
                .andExpect(jsonPath("$.detalles").isArray());
    }

    @Test
    void ventaFinanciadaDeClienteInhabilitadoDevuelve422() throws Exception {
        when(ventaService.registrarVentaFinanciada(any(VentaRequest.class)))
                .thenThrow(new ClienteInhabilitadoException("El cliente esta inhabilitado para operar"));

        mockMvc.perform(post("/ventas/financiada")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.mensaje").value("El cliente esta inhabilitado para operar"));
    }
}