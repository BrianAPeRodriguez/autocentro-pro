package com.autocentro.service.pago;

import com.autocentro.entity.TipoVenta;

import java.math.BigDecimal;

public interface CalculadoraPago {

    ResultadoPago calcular(BigDecimal subtotal);

    TipoVenta getTipoVenta();
}
