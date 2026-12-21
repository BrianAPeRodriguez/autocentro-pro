package com.autocentro.reporte.datos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record ReporteRotacionDatos(
        LocalDate desde,
        LocalDate hasta,
        List<FilaRotacion> filas,
        long totalUnidades,
        BigDecimal totalRecaudacion) {

    public int cantidad() {
        return filas.size();
    }

    public Optional<FilaRotacion> masVendido() {
        return filas.stream().max(Comparator.comparingLong(FilaRotacion::unidades));
    }

    public Optional<FilaRotacion> menosVendido() {
        return filas.stream().min(Comparator.comparingLong(FilaRotacion::unidades));
    }
}
