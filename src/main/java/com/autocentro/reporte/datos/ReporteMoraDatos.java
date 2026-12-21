package com.autocentro.reporte.datos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteMoraDatos(
        LocalDate fechaCorte,
        BigDecimal tasaMoraDiaria,
        List<FilaMora> filas,
        BigDecimal totalImporte,
        BigDecimal totalMora,
        BigDecimal totalConMora) {

    public int cantidad() {
        return filas.size();
    }
}