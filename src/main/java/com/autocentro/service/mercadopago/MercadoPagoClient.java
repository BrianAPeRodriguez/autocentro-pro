package com.autocentro.service.mercadopago;

import com.autocentro.dto.request.MercadoPagoPreferenciaRequest;
import com.autocentro.dto.response.MercadoPagoPagoResponse;
import com.autocentro.dto.response.MercadoPagoPreferenciaResponse;
import com.autocentro.exception.MercadoPagoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Component
public class MercadoPagoClient {

    private final RestClient restClient;
    private final String notificationUrl;

    public MercadoPagoClient(@Value("${mercado-pago.access-token:}") String accessToken,
                             @Value("${mercado-pago.base-url:https://api.mercadopago.com}") String baseUrl,
                             @Value("${mercado-pago.notification-url:}") String notificationUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + accessToken)
                .build();
        this.notificationUrl = notificationUrl == null ? "" : notificationUrl.trim();
    }

    public Optional<String> getNotificationUrl() {
        return notificationUrl.isBlank() ? Optional.empty() : Optional.of(notificationUrl);
    }

    public MercadoPagoPreferenciaResponse crearPreferencia(MercadoPagoPreferenciaRequest request) {
        try {
            MercadoPagoPreferenciaResponse response = restClient.post()
                    .uri("/checkout/preferences")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(MercadoPagoPreferenciaResponse.class);
            if (response == null || (response.getInit_point() == null && response.getSandbox_init_point() == null)) {
                throw new MercadoPagoException("Mercado Pago no devolvio el link de pago");
            }
            return response;
        } catch (RestClientException e) {
            throw new MercadoPagoException("No se pudo crear la preferencia de pago en Mercado Pago", e);
        }
    }

    public MercadoPagoPagoResponse obtenerPago(String pagoId) {
        try {
            MercadoPagoPagoResponse response = restClient.get()
                    .uri("/v1/payments/{id}", pagoId)
                    .retrieve()
                    .body(MercadoPagoPagoResponse.class);
            if (response == null) {
                throw new MercadoPagoException("Mercado Pago no devolvio el pago " + pagoId);
            }
            return response;
        } catch (RestClientException e) {
            throw new MercadoPagoException("No se pudo consultar el pago " + pagoId + " en Mercado Pago", e);
        }
    }
}
