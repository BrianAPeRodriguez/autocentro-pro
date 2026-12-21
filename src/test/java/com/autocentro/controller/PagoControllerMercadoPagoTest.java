package com.autocentro.controller;

import com.autocentro.dto.response.PagoMercadoPagoResponse;
import com.autocentro.entity.MedioPago;
import com.autocentro.exception.MercadoPagoException;
import com.autocentro.exception.RecursoNoEncontradoException;
import com.autocentro.service.PagoService;
import com.autocentro.service.mercadopago.MercadoPagoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PagoControllerMercadoPagoTest {

    private PagoService pagoService;
    private MercadoPagoService mercadoPagoService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        pagoService = mock(PagoService.class);
        mercadoPagoService = mock(MercadoPagoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new PagoController(pagoService, mercadoPagoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void devuelveElLinkDePagoDeLaPreferencia() throws Exception {
        UUID ventaId = UUID.randomUUID();
        UUID cuotaId = UUID.randomUUID();
        when(mercadoPagoService.crearCheckout(any(UUID.class))).thenReturn(respuesta(ventaId, cuotaId));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/mercadopago", ventaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ventaId").value(ventaId.toString()))
                .andExpect(jsonPath("$.cuotaId").value(cuotaId.toString()))
                .andExpect(jsonPath("$.medioPago").value("MERCADO_PAGO"))
                .andExpect(jsonPath("$.preferenceId").value("PREF-123"))
                .andExpect(jsonPath("$.initPoint").value(
                        "https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123"));
    }

    @Test
    void devuelve404SiLaVentaNoExiste() throws Exception {
        UUID ventaId = UUID.randomUUID();
        when(mercadoPagoService.crearCheckout(any(UUID.class)))
                .thenThrow(new RecursoNoEncontradoException("Venta", ventaId));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/mercadopago", ventaId))
                .andExpect(status().isNotFound());
    }

    @Test
    void devuelve409SiNoHayCuotasPendientes() throws Exception {
        UUID ventaId = UUID.randomUUID();
        when(mercadoPagoService.crearCheckout(any(UUID.class)))
                .thenThrow(new IllegalStateException("No hay cuotas pendientes para cobrar"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/mercadopago", ventaId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("No hay cuotas pendientes para cobrar"));
    }

    @Test
    void devuelve502SiMercadoPagoNoResponde() throws Exception {
        UUID ventaId = UUID.randomUUID();
        when(mercadoPagoService.crearCheckout(any(UUID.class)))
                .thenThrow(new MercadoPagoException("No se pudo crear la preferencia de pago en Mercado Pago"));

        mockMvc.perform(post("/ventas/{ventaId}/cobros/mercadopago", ventaId))
                .andExpect(status().isBadGateway());
    }

    private PagoMercadoPagoResponse respuesta(UUID ventaId, UUID cuotaId) {
        PagoMercadoPagoResponse response = new PagoMercadoPagoResponse();
        response.setVentaId(ventaId);
        response.setCuotaId(cuotaId);
        response.setNumeroCuota(1);
        response.setMedioPago(MedioPago.MERCADO_PAGO);
        response.setMonto(new BigDecimal("1210.00"));
        response.setPreferenceId("PREF-123");
        response.setInitPoint("https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123");
        response.setSandboxInitPoint("https://sandbox.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-123");
        return response;
    }
}
