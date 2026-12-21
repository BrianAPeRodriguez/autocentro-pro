package com.autocentro.dto.request;

import com.autocentro.entity.MedioPago;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class PagoRequestValidacionTest {

    private static Validator validator;

    @BeforeAll
    static void crearValidador() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private static <T> Set<String> mensajes(T objeto) {
        Set<String> mensajes = new HashSet<>();
        for (ConstraintViolation<T> violacion : validator.validate(objeto)) {
            mensajes.add(violacion.getMessage());
        }
        return mensajes;
    }



    @Test
    void unaTarjetaValidaNoTieneErrores() {
        PagoTarjetaRequest request = new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "123");

        assertTrue(mensajes(request).isEmpty());
    }

    @Test
    void elNumeroDeTarjetaEsObligatorio() {
        PagoTarjetaRequest request = new PagoTarjetaRequest(null, "Ana Gomez", "12/30", "123");

        assertTrue(mensajes(request).contains("El numero de tarjeta es obligatorio"));
    }

    @Test
    void elNumeroDeTarjetaDebeTener16Digitos() {
        PagoTarjetaRequest corto = new PagoTarjetaRequest("123", "Ana Gomez", "12/30", "123");
        PagoTarjetaRequest conLetras = new PagoTarjetaRequest("411111111111111a", "Ana Gomez", "12/30", "123");

        assertEquals(Set.of("El numero de tarjeta debe tener 16 digitos"), mensajes(corto));
        assertEquals(Set.of("El numero de tarjeta debe tener 16 digitos"), mensajes(conLetras));
    }

    @Test
    void elCvvEsObligatorio() {
        PagoTarjetaRequest request = new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", null);

        assertEquals(Set.of("El CVV es obligatorio"), mensajes(request));
    }

    @Test
    void elCvvDebeTenerTresDigitos() {
        PagoTarjetaRequest corto = new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "12");
        PagoTarjetaRequest conLetras = new PagoTarjetaRequest("4111111111111111", "Ana Gomez", "12/30", "12a");

        assertEquals(Set.of("El CVV debe tener 3 digitos"), mensajes(corto));
        assertEquals(Set.of("El CVV debe tener 3 digitos"), mensajes(conLetras));
    }

    @Test
    void sePuedenAcumularVariosErrores() {
        PagoTarjetaRequest request = new PagoTarjetaRequest("123", "Ana Gomez", "12/30", "12");

        assertEquals(Set.of("El numero de tarjeta debe tener 16 digitos", "El CVV debe tener 3 digitos"),
                mensajes(request));
    }

    @Test
    void elRequestDeTarjetaSeIdentificaComoMedioTarjeta() {
        assertEquals(MedioPago.TARJETA, new PagoTarjetaRequest().getMedioPago());
    }

    // ---------- billetera ----------

    @Test
    void unaBilleteraConTokenNoTieneErrores() {
        assertTrue(mensajes(new PagoBilleteraRequest("TOKEN-ABC123")).isEmpty());
    }

    @Test
    void elTokenDeBilleteraEsObligatorio() {
        assertEquals(Set.of("El token de la billetera es obligatorio"),
                mensajes(new PagoBilleteraRequest(null)));
        assertEquals(Set.of("El token de la billetera es obligatorio"),
                mensajes(new PagoBilleteraRequest("")));
        assertEquals(Set.of("El token de la billetera es obligatorio"),
                mensajes(new PagoBilleteraRequest("   ")));
    }

    @Test
    void elRequestDeBilleteraSeIdentificaComoMedioBilletera() {
        assertEquals(MedioPago.BILLETERA, new PagoBilleteraRequest().getMedioPago());
    }
}