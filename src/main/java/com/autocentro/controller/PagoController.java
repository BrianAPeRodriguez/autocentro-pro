package com.autocentro.controller;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.dto.response.PagoMercadoPagoResponse;
import com.autocentro.dto.response.PagoResponse;
import com.autocentro.service.PagoService;
import com.autocentro.service.mercadopago.MercadoPagoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Cobros", description = "Cobro de las cuotas de una venta con tarjeta, billetera digital o Mercado Pago")
@RestController
@RequestMapping("/ventas/{ventaId}/cobros")
public class PagoController {

    private final PagoService pagoService;
    private final MercadoPagoService mercadoPagoService;

    public PagoController(PagoService pagoService, MercadoPagoService mercadoPagoService) {
        this.pagoService = pagoService;
        this.mercadoPagoService = mercadoPagoService;
    }

    @Operation(summary = "Cobra una cuota con tarjeta",
            description = "Registra el pago de una cuota con los datos de la tarjeta y la marca el como pagada.")
    @PostMapping("/tarjeta")
    public PagoResponse cobrarConTarjeta(
            @Parameter(description = "Identificador de la venta a la que pertenece la cuota", required = true)
            @PathVariable UUID ventaId,
            @Valid @RequestBody PagoTarjetaRequest request) {
        return pagoService.cobrarConTarjeta(ventaId, request);
    }

    @Operation(summary = "Cobra una cuota con billetera digital",
            description = "Registra el pago de una cuota desde una billetera digital y la marca como pagada.")
    @PostMapping("/billetera")
    public PagoResponse cobrarConBilletera(
            @Parameter(description = "Identificador de la venta a la que pertenece la cuota", required = true)
            @PathVariable UUID ventaId,
            @Valid @RequestBody PagoBilleteraRequest request) {
        return pagoService.cobrarConBilletera(ventaId, request);
    }

    // crea la preferencia de Checkout Pro y devuelve el link de pago; la cuota se paga cuando llega el webhook
    @Operation(summary = "Genera el link de pago de Mercado Pago",
            description = "Crea la preferencia de Checkout Pro y devuelve el link de pago. "
                    + "La cuota queda como pagada cuando llega la notificacion del webhook.")
    @PostMapping("/mercadopago")
    public PagoMercadoPagoResponse cobrarConMercadoPago(
            @Parameter(description = "Identificador de la venta a la que pertenece la cuota", required = true)
            @PathVariable UUID ventaId) {
        return mercadoPagoService.crearCheckout(ventaId);
    }
}
