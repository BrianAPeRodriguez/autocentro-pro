package com.autocentro.service.pago;

import com.autocentro.entity.Dinero;
import com.autocentro.entity.TipoVenta;
import com.autocentro.entity.ZonaHoraria;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PagoFinanciado implements CalculadoraPago {

    private static final int CANTIDAD_CUOTAS = 12;

    private final BigDecimal recargo;

    public PagoFinanciado(BigDecimal recargo) {
        if (recargo == null) {
            throw new IllegalArgumentException("El recargo es obligatorio");
        }
        this.recargo = recargo;
    }

    @Override
    public ResultadoPago calcular(BigDecimal subtotal) {
        BigDecimal total = Dinero.normalizar(subtotal.multiply(BigDecimal.ONE.add(recargo)));
        BigDecimal importeCuota = total.divide(BigDecimal.valueOf(CANTIDAD_CUOTAS), Dinero.ESCALA, Dinero.REDONDEO);
        BigDecimal importeUltima = total.subtract(importeCuota.multiply(BigDecimal.valueOf(CANTIDAD_CUOTAS - 1L)));
        LocalDate hoy = ZonaHoraria.hoy();
        List<CuotaCalculada> cuotas = new ArrayList<>();
        for (int numero = 1; numero <= CANTIDAD_CUOTAS; numero++) {
            BigDecimal importe = numero == CANTIDAD_CUOTAS ? importeUltima : importeCuota;
            cuotas.add(new CuotaCalculada(numero, importe, hoy.plusDays(30L * numero)));
        }
        return new ResultadoPago(total, cuotas);
    }

    @Override
    public TipoVenta getTipoVenta() {
        return TipoVenta.AHORA_12;
    }

    public BigDecimal getRecargo() {
        return recargo;
    }
}
