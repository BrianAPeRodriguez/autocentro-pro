package com.autocentro.entity;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class CuotaStateTest {

    @Test
    void pasarDeAdeudadaAPagadaExitosamente() {
        Cuota cuota = new Cuota();
        cuota.setEstadoEnum(EstadoCuota.ADEUDADA);
        cuota.setFechaVencimiento(LocalDate.now().plusDays(10));

        cuota.pagar();

        assertEquals(EstadoCuota.PAGADA, cuota.getEstadoEnum());
    }

    @Test
    void lanzarExcepcionAlIntentarPagarCuotaPagada() {
        Cuota cuota = new Cuota();
        cuota.setEstadoEnum(EstadoCuota.PAGADA);

        assertThrows(IllegalStateException.class, cuota::pagar);
    }
}