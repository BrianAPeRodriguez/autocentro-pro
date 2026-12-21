package com.autocentro.reporte.datos;

import java.math.BigDecimal;

public record FilaRotacion(
        String nombre,
        String tipo,
        long unidades,
        BigDecimal recaudacion,
        String stockRemanente) {
}
