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
class PasarelaTarjetaTest {

    private static final BigDecimal MONTO = new BigDecimal("1500.00");

    private final PasarelaTarjeta pasarela = new PasarelaTarjeta();

    private PagoTarjetaRequest tarjeta(String numero, String cvv) {
        return new PagoTarjetaRequest(numero, "Ana Gomez", "12/30", cvv);
    }



    @Test
    void apruebaUnaTarjetaValida() {
        ResultadoPasarela resultado = pasarela.procesar(tarjeta("4111111111111111", "123"), MONTO);

        assertTrue(resultado.isAprobado());
        assertNotNull(resultado.getCodigoAutorizacion());
        assertTrue(resultado.getCodigoAutorizacion().startsWith("AUT-"));
        assertEquals(12, resultado.getCodigoAutorizacion().length());
        assertEquals("Pago aprobado", resultado.getMensaje());
    }

    @ParameterizedTest
    @ValueSource(strings = {"4111111111111111", "5500000000000004", "4000000000000009", "1234567890123456"})
    void apruebaCualquierTarjetaValidaQueNoTerminaEnCero(String numero) {
        ResultadoPasarela resultado = pasarela.procesar(tarjeta(numero, "123"), MONTO);

        assertTrue(resultado.isAprobado());
    }

    @Test
    void cadaAprobacionGeneraUnCodigoDeAutorizacionDistinto() {
        String primero = pasarela.procesar(tarjeta("4111111111111111", "123"), MONTO).getCodigoAutorizacion();
        String segundo = pasarela.procesar(tarjeta("4111111111111111", "123"), MONTO).getCodigoAutorizacion();

        assertNotEquals(primero, segundo);
    }



    @Test
    void rechazaUnaTarjetaTerminadaEnCero() {
        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta("4111111111111110", "123"), MONTO));

        assertEquals("La tarjeta fue rechazada", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"4111111111111110", "5500000000000000", "0000000000000000"})
    void rechazaTodasLasTarjetasTerminadasEnCero(String numero) {
        assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta(numero, "123"), MONTO));
    }

    @Test
    void rechazaUnCvvInvalido() {
        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta("4111111111111111", "12"), MONTO));

        assertEquals("CVV invalido", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1", "12", "1234", "abc", "12a"})
    void rechazaCvvQueNoTieneTresDigitos(String cvv) {
        assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta("4111111111111111", cvv), MONTO));
    }

    @Test
    void rechazaUnCvvNulo() {
        assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta("4111111111111111", null), MONTO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "123", "411111111111111", "41111111111111111", "4111-1111-1111-1111",
            "411111111111111a"})
    void rechazaUnNumeroDeTarjetaMalFormado(String numero) {
        PagoRechazadoException error = assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta(numero, "123"), MONTO));

        assertEquals("Numero de tarjeta invalido", error.getMessage());
    }

    @Test
    void rechazaUnNumeroDeTarjetaNulo() {
        assertThrows(PagoRechazadoException.class,
                () -> pasarela.procesar(tarjeta(null, "123"), MONTO));
    }

  
    @Test
    void unMontoNuloCeroONegativoEsUnArgumentoInvalido() {
        PagoTarjetaRequest request = tarjeta("4111111111111111", "123");

        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(request, null));
        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(request, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> pasarela.procesar(request, new BigDecimal("-10")));
    }

    @Test
    void unRequestQueNoEsDeTarjetaEsUnArgumentoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> pasarela.procesar(new PagoBilleteraRequest("TOKEN-ABC123"), MONTO));
    }

    @Test
    void esLaPasarelaDelMedioTarjeta() {
        assertEquals(MedioPago.TARJETA, pasarela.getMedioPago());
    }
}