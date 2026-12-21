package com.autocentro.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

// Zona horaria del negocio: las fechas y horas del sistema se toman de Argentina,
// no del reloj de la maquina donde corre la aplicacion.
public final class ZonaHoraria {

    public static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");

    private ZonaHoraria() {
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }
}
