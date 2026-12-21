package com.autocentro.reporte.datos;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FilaMora(
        String cliente,
        String comprobante,
        int numeroCuota,
        LocalDate vencimiento,
        long diasMora,
        BigDecimal importe,
        BigDecimal mora,
        BigDecimal importeConMora) {
}