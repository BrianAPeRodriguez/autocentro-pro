package com.autocentro.service.mercadopago;

import com.autocentro.dto.request.MercadoPagoWebhookRequest;
import com.autocentro.dto.response.PagoMercadoPagoResponse;

import java.util.UUID;

public interface MercadoPagoService {

    PagoMercadoPagoResponse crearCheckout(UUID ventaId);

    void procesarNotificacion(MercadoPagoWebhookRequest request);
}
