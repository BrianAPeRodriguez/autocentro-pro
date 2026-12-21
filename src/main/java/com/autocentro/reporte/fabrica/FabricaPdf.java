package com.autocentro.reporte.fabrica;

import com.autocentro.reporte.FormatoReporte;
import com.autocentro.reporte.generador.GeneradorPdf;
import com.autocentro.reporte.generador.GeneradorReporte;
import org.springframework.stereotype.Component;

@Component
public class FabricaPdf implements FabricaReportes {

    @Override
    public FormatoReporte getFormato() {
        return FormatoReporte.PDF;
    }

    @Override
    public GeneradorReporte crearGenerador() {
        return new GeneradorPdf();
    }
}
