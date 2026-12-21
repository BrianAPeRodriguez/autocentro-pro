package com.autocentro.service.pago;

import com.autocentro.entity.Dinero;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.ZonaHoraria;

import java.math.BigDecimal;
import java.util.List;

public class PagoContado implements CalculadoraPago {

    private final BigDecimal descuento;

    public PagoContado(BigDecimal descuento) {
        if (descuento == null) {
            throw new IllegalArgumentException("El descuento es obligatorio");
        }
        this.descuento = descuento;
    }

    @Override
    public ResultadoPago calcular(BigDecimal subtotal) {
        BigDecimal total = Dinero.normalizar(subtotal.multiply(BigDecimal.ONE.subtract(descuento)));
        CuotaCalculada cuota = new CuotaCalculada(1, total, ZonaHoraria.hoy());
        return new ResultadoPago(total, List.of(cuota));
    }

    @Override
    public TipoVenta getTipoVenta() {
        return TipoVenta.CONTADO;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }
}
