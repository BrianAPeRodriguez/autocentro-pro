package com.autocentro.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DineroTest {

    @Test
    void normalizaADosDecimalesConRedondeoHalfUp() {
        assertEquals(new BigDecimal("1000.00"), Dinero.normalizar(new BigDecimal("1000")));
        assertEquals(new BigDecimal("1.01"), Dinero.normalizar(new BigDecimal("1.005")));
        assertEquals(new BigDecimal("0.10"), Dinero.de("0.10"));
    }

    @Test
    void multiplicaCantidadYNormaliza() {
        assertEquals(new BigDecimal("3001.67"), Dinero.multiplicar(new BigDecimal("1000.555"), 3));
    }

    @Test
    void sumaYRestanormalizando() {
        assertEquals(new BigDecimal("0.30"), Dinero.sumar(new BigDecimal("0.1"), new BigDecimal("0.2")));
        assertEquals(new BigDecimal("66.67"), Dinero.restar(new BigDecimal("100.00"), new BigDecimal("33.33")));
    }
}
