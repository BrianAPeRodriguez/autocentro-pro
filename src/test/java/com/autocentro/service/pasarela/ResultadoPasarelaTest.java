package com.autocentro.service.pasarela;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ResultadoPasarelaTest {

    @Test
    void aprobadoTraeElCodigoDeAutorizacion() {
        ResultadoPasarela resultado = ResultadoPasarela.aprobado("AUT-12345678");

        assertTrue(resultado.isAprobado());
        assertEquals("AUT-12345678", resultado.getCodigoAutorizacion());
        assertEquals("Pago aprobado", resultado.getMensaje());
    }

    @Test
    void rechazadoTraeElMotivoYNoTieneCodigoDeAutorizacion() {
        ResultadoPasarela resultado = ResultadoPasarela.rechazado("Fondos insuficientes");

        assertFalse(resultado.isAprobado());
        assertNull(resultado.getCodigoAutorizacion());
        assertEquals("Fondos insuficientes", resultado.getMensaje());
    }
}