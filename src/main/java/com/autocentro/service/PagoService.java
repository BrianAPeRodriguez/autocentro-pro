package com.autocentro.service;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.dto.response.PagoResponse;

import java.util.UUID;

public interface PagoService {

    PagoResponse cobrarConTarjeta(UUID ventaId, PagoTarjetaRequest request);

    PagoResponse cobrarConBilletera(UUID ventaId, PagoBilleteraRequest request);
}
