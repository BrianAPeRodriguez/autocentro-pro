package com.autocentro.reporte.generador;

import com.autocentro.reporte.dto.ReporteDocumento;

public interface GeneradorReporte {

    byte[] generar(ReporteDocumento documento);

    String getContentType();

    String getExtension();
}
