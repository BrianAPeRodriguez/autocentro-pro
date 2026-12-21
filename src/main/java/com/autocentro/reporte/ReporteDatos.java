package com.autocentro.reporte;

import com.autocentro.reporte.dto.ReporteDocumento;

import java.time.LocalDate;

public interface ReporteDatos {

    TipoReporte getTipo();

    ReporteDocumento generar(LocalDate desde, LocalDate hasta);
}
