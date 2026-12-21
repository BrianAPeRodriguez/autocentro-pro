package com.autocentro.controller;

import com.autocentro.reporte.FormatoReporte;
import com.autocentro.reporte.ReporteFacade;
import com.autocentro.reporte.TipoReporte;
import com.autocentro.reporte.dto.ArchivoReporte;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "Reportes", description = "Reportes exportables del negocio en PDF y Excel")
@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {

    private final ReporteFacade reporteFacade;

    public ReporteController(ReporteFacade reporteFacade) {
        this.reporteFacade = reporteFacade;
    }

    @Operation(summary = "Descarga un reporte en PDF o Excel",
              description = "Tipos disponibles: ventas, mora, rotacion y demo. "
                    + "Los reportes de ventas y rotacion exigen el rango de fechas desde y hasta.")
    @ApiResponse(responseCode = "200", description = "Archivo generado con el reporte",
            content = @Content(mediaType = "application/octet-stream",
                    schema = @Schema(type = "string", format = "binary")))
    @ApiResponse(responseCode = "400", description = "Parametros invalidos o reporte no implementado",
            content = @Content(mediaType = "application/json"))
    @GetMapping("/{tipo}")
    public ResponseEntity<byte[]> descargar(
                @Parameter(description = "Tipo de reporte: ventas, mora, rotacion o demo",
                    example = "ventas", required = true)
            @PathVariable String tipo,
            @Parameter(description = "Formato de salida: pdf o excel", example = "pdf", required = true)
            @RequestParam String formato,
            @Parameter(description = "Fecha inicial del periodo (YYYY-MM-DD)", example = "2026-11-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final del periodo (YYYY-MM-DD)", example = "2026-11-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        ArchivoReporte archivo = reporteFacade.generar(
                TipoReporte.desde(tipo), FormatoReporte.desde(formato), desde, hasta);
        return responder(archivo);
    }

    private ResponseEntity<byte[]> responder(ArchivoReporte archivo) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, archivo.getContentType())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(archivo.getNombreArchivo()).build().toString())
                .contentLength(archivo.getContenido().length)
                .body(archivo.getContenido());
    }
}
