package com.autocentro.controller;

import com.autocentro.dto.request.MercadoPagoWebhookRequest;
import com.autocentro.service.mercadopago.MercadoPagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Webhooks", description = "Notificaciones de Mercado Pago sobre el estado de los pagos")
@RestController
@RequestMapping("/webhooks/mercadopago")
public class MercadoPagoWebhookController {

    private final MercadoPagoService mercadoPagoService;

    public MercadoPagoWebhookController(MercadoPagoService mercadoPagoService) {
        this.mercadoPagoService = mercadoPagoService;
    }

    @Operation(summary = "Recibe la notificacion de un pago de Mercado Pago",
            description = "MercadoPago notifica el estado de los pagos por esta direccion. "
                    + "Cuando el pago queda aprobado, la cuota asociada se marca como pagada.")
    @PostMapping
    public ResponseEntity<Void> recibir(@RequestBody(required = false) MercadoPagoWebhookRequest request) {
        mercadoPagoService.procesarNotificacion(request);
        return ResponseEntity.ok().build();
    }
}
