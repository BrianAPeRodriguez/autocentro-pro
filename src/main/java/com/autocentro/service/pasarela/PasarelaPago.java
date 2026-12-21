package com.autocentro.service.pasarela;

import com.autocentro.dto.request.PagoRequest;
import com.autocentro.entity.MedioPago;

import java.math.BigDecimal;

public interface PasarelaPago {

    ResultadoPasarela procesar(PagoRequest request, BigDecimal monto);

    MedioPago getMedioPago();
}
