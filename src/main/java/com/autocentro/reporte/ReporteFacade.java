package com.autocentro.reporte;

import com.autocentro.entity.ZonaHoraria;
import com.autocentro.reporte.dto.ArchivoReporte;
import com.autocentro.reporte.dto.ReporteDocumento;
import com.autocentro.reporte.fabrica.FabricaReportes;
import com.autocentro.reporte.generador.GeneradorReporte;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ReporteFacade {

    private final Map<TipoReporte, ReporteDatos> reportes;
    private final Map<FormatoReporte, FabricaReportes> fabricas;

    public ReporteFacade(List<ReporteDatos> reportes, List<FabricaReportes> fabricas) {
        this.reportes = new EnumMap<>(TipoReporte.class);
        for (ReporteDatos reporte : reportes) {
            this.reportes.put(reporte.getTipo(), reporte);
        }
        this.fabricas = new EnumMap<>(FormatoReporte.class);
        for (FabricaReportes fabrica : fabricas) {
            this.fabricas.put(fabrica.getFormato(), fabrica);
        }
    }

    public ArchivoReporte generar(TipoReporte tipo, FormatoReporte formato, LocalDate desde, LocalDate hasta) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de reporte es obligatorio");
        }
        if (formato == null) {
            throw new IllegalArgumentException("El formato del reporte es obligatorio");
        }
        validarFechas(tipo, desde, hasta);

        FabricaReportes fabrica = fabricas.get(formato);
        if (fabrica == null) {
            throw new IllegalArgumentException("Formato no soportado: " + formato.getCodigo());
        }

        ReporteDatos reporte = reportes.get(tipo);
        if (reporte == null) {
            throw new IllegalArgumentException("El reporte " + tipo.getEtiqueta() + " no esta disponible");
        }

        ReporteDocumento documento = tipo.requiereRangoDeFechas()
                ? reporte.generar(desde, hasta)
                : reporte.generar(null, null);

        GeneradorReporte generador = fabrica.crearGenerador();
        byte[] contenido = generador.generar(documento);
        String nombreArchivo = nombreArchivo(tipo, desde, hasta, generador.getExtension());
        return new ArchivoReporte(contenido, nombreArchivo, generador.getContentType());
    }

    private void validarFechas(TipoReporte tipo, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
        if (tipo.requiereRangoDeFechas() && (desde == null || hasta == null)) {
            throw new IllegalArgumentException(
                    "Las fechas 'desde' y 'hasta' son obligatorias para el reporte " + tipo.getEtiqueta());
        }
    }

    private String nombreArchivo(TipoReporte tipo, LocalDate desde, LocalDate hasta, String extension) {
        String codigo = tipo.name().toLowerCase(Locale.ROOT);
        String periodo = tipo.requiereRangoDeFechas()
                ? desde + "_" + hasta
                : ZonaHoraria.hoy().toString();
        return "reporte-" + codigo + "-" + periodo + "." + extension;
    }
}
