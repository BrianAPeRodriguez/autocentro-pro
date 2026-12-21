package com.autocentro.reporte.fabrica;

import com.autocentro.reporte.FormatoReporte;
import com.autocentro.reporte.generador.GeneradorReporte;

public interface FabricaReportes {

    FormatoReporte getFormato();

    GeneradorReporte crearGenerador();
}
