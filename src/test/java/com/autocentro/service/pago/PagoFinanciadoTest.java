package com.autocentro.service.pago;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PagoFinanciadoTest {

    @Test
    void doceCuotasSumanElTotalYLaUltimaAbsorbeElResto() {
        PagoFinanciado pago = new PagoFinanciado(new BigDecimal("0.20"));

        ResultadoPago resultado = pago.calcular(new BigDecimal("1000.01"));

        assertEquals(12, resultado.getCuotas().size());
        assertEquals(0, new BigDecimal("1200.01").compareTo(resultado.getTotal()));
        assertEquals(0, new BigDecimal("100.00").compareTo(resultado.getCuotas().get(0).getImporte()));
        assertEquals(0, new BigDecimal("100.01").compareTo(resultado.getCuotas().get(11).getImporte()));

        BigDecimal suma = resultado.getCuotas().stream()
                .map(CuotaCalculada::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, resultado.getTotal().compareTo(suma));
    }
}
