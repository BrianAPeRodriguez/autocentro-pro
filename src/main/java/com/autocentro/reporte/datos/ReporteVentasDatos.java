package com.autocentro.reporte.datos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteVentasDatos(
        LocalDate desde,
        LocalDate hasta,
        List<FilaVenta> filas,
        BigDecimal totalSubtotal,
        BigDecimal totalDescuento,
        BigDecimal totalRecargo,
        BigDecimal total) {

    public int cantidad() {
        return filas.size();
    }
}