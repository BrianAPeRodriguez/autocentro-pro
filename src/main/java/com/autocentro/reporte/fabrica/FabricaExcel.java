package com.autocentro.reporte.fabrica;

import com.autocentro.reporte.FormatoReporte;
import com.autocentro.reporte.generador.GeneradorExcel;
import com.autocentro.reporte.generador.GeneradorReporte;
import org.springframework.stereotype.Component;

@Component
public class FabricaExcel implements FabricaReportes {

    @Override
    public FormatoReporte getFormato() {
        return FormatoReporte.EXCEL;
    }

    @Override
    public GeneradorReporte crearGenerador() {
        return new GeneradorExcel();
    }
}
