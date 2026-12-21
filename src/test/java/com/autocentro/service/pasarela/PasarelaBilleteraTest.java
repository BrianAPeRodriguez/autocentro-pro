package com.autocentro.service.pasarela;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.entity.MedioPago;
import com.autocentro.exception.PagoRechazadoException;

// Las lambdas de assertThrows tienen que lanzar la excepcion esperada: es el patron
// correcto en tests, por eso se silencia la regla S5778.
@SuppressWarnings("java:S5778")
class PasarelaBilleteraTest {

    private static final BigDecimal MONTO = new BigDecimal("1500.00");

    private final PasarelaBilletera pasarela = new PasarelaBilletera();

    // ---------- aprobadas ----------

    @Test
    void apruebaUnTokenValido() {
        ResultadoPasarela resultado = pasarela.procesar(new PagoBilleteraRequest("TOKEN-ABC123"), MONTO);

        assertTrue(resultado.isAprobado());
        assertNotNull(resultado.getCodigoAutorizacion());
        assertTrue(resultado.getCodigoAutorizacion().startsWith("AUT-"));
        assertEquals(12, resultado.getCodigoAutorizacion().length());
        assertEquals("Pago aprobado", resultado.getMensaje());
    }

    @ParameterizedTest
    @ValueSource(strings = {"TOKEN-ABC123", "WALLET-9", "abc", "TOKEN-RECHAZADO-1"})
    void apruebaCualquierTokenQueNoTerminaEnCeroNiEsRechazado(String token) {
        ResultadoPasarela resultado = pasarela.procesar(new PagoBilleteraRequest(token), MONTO);

        assertTrue(resultado.isAprobado());
    }

    @Test
    void cadaAprobacionGeneraUnCodigoDeAutorizacionDistinto() {
        PagoBilleteraRequest request = new PagoBilleteraRequest("TOKEN-ABC123");

        String primero = pasarela.procesar(request, MONTO).getCodigoAutorizacion();
        String segundo = pasarela.procesar(request, MONTO).getCodigoAutorizacion();

        assertNotEquals(primero, segundo);
    }

    // ---------- rechazadas ----------

    @ParameterizedTest
    @ValueSource(strings = {"RECHAZADO", "rechazado", "Rechazado"})
    void rechazaUnTokenExplicitamenteRechazadoSinImportarMayusculas(String token) {
        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(new PagoBilleteraRequest(token), MONTO));

        assertEquals("La billetera rechazo el pago", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"TOKEN-ABC120", "0", "WALLET-10"})
    void rechazaUnTokenTerminadoEnCero(String token) {
        assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(new PagoBilleteraRequest(token), MONTO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void rechazaUnTokenVacio(String token) {
        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(new PagoBilleteraRequest(token), MONTO));

        assertEquals("Token de billetera invalido", error.getMessage());
    }

    @Test
    void rechazaUnTokenNulo() {
        assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(new PagoBilleteraRequest(null), MONTO));
    }

    // ---------- errores de uso (no son rechazos de la billetera) ----------

    @Test
    void unMontoNuloCeroONegativoEsUnArgumentoInvalido() {
        PagoBilleteraRequest request = new PagoBilleteraRequest("TOKEN-ABC123");

        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(request, null));
        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(request, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(request, new BigDecimal("-10")));
    }

    @Test
    void unRequestQueNoEsDeBilleteraEsUnArgumentoInvalido() {
        PagoTarjetaRequest tarjeta = new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "123");

        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(tarjeta, MONTO));
    }

    @Test
    void esLaPasarelaDelMedioBilletera() {
        assertEquals(MedioPago.BILLETERA, pasarela.getMedioPago());
    }
}