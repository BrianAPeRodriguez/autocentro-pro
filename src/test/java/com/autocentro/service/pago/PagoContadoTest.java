package com.autocentro.service.pago;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PagoContadoTest {

    @Test
    void aplicaDescuentoYRedondeaElTotal() {
        PagoContado pago = new PagoContado(new BigDecimal("0.10"));

        ResultadoPago resultado = pago.calcular(new BigDecimal("1000.05"));

        assertEquals(0, new BigDecimal("900.05").compareTo(resultado.getTotal()));
        assertEquals(0, new BigDecimal("900.05").compareTo(resultado.getCuotas().get(0).getImporte()));
    }
}
