package com.autocentro.reporte.datos;

import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.TipoVenta;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FilaVenta(
        String comprobante,
        LocalDateTime fecha,
        String cliente,
        TipoVenta tipoVenta,
        EstadoVenta estado,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal recargo,
        BigDecimal total) {
}