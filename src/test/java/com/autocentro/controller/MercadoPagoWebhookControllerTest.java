package com.autocentro.controller;

import com.autocentro.dto.request.MercadoPagoWebhookRequest;
import com.autocentro.exception.MercadoPagoException;
import com.autocentro.service.mercadopago.MercadoPagoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MercadoPagoWebhookControllerTest {

    private MercadoPagoService mercadoPagoService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mercadoPagoService = mock(MercadoPagoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new MercadoPagoWebhookController(mercadoPagoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void devuelve200AnteUnaNotificacionDePago() throws Exception {
        doNothing().when(mercadoPagoService).procesarNotificacion(any(MercadoPagoWebhookRequest.class));

        mockMvc.perform(post("/webhooks/mercadopago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"type\": \"payment\", \"data\": { \"id\": \"123456\" } }"))
                .andExpect(status().isOk());

        verify(mercadoPagoService).procesarNotificacion(any(MercadoPagoWebhookRequest.class));
    }

    @Test
    void devuelve200AnteUnaNotificacionDeOtroTipo() throws Exception {
        doNothing().when(mercadoPagoService).procesarNotificacion(any(MercadoPagoWebhookRequest.class));

        mockMvc.perform(post("/webhooks/mercadopago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"type\": \"merchant_order\", \"data\": { \"id\": \"123456\" } }"))
                .andExpect(status().isOk());

        verify(mercadoPagoService).procesarNotificacion(any(MercadoPagoWebhookRequest.class));
    }

    @Test
    void devuelve502SiFallaLaComunicacionConMercadoPago() throws Exception {
        doThrow(new MercadoPagoException("No se pudo consultar el pago 123456 en Mercado Pago"))
                .when(mercadoPagoService).procesarNotificacion(any(MercadoPagoWebhookRequest.class));

        mockMvc.perform(post("/webhooks/mercadopago")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"type\": \"payment\", \"data\": { \"id\": \"123456\" } }"))
                .andExpect(status().isBadGateway());
    }
}
