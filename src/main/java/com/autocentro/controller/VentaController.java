package com.autocentro.controller;

import com.autocentro.dto.request.VentaRequest;
import com.autocentro.dto.response.VentaResponse;
import com.autocentro.entity.EstadoVenta;
import com.autocentro.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Tag(name = "Ventas", description = "Registro y consulta de ventas de contado y financiadas")
@RestController
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    // venta de contado: aplica el descuento y genera una sola cuota
    @Operation(summary = "Registra una venta de contado",
            description = "Aplica el descuento por pago de contado y genera una unica cuota a cobrar.")
    @PostMapping("/contado")
    public ResponseEntity<VentaResponse> registrarContado(@RequestBody VentaRequest request) {
        VentaResponse venta = ventaService.registrarVentaContado(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(venta);
    }

    // venta financiada (Ahora 12): aplica el recargo y genera 12 cuotas
    @Operation(summary = "Registra una venta financiada con Ahora 12",
            description = "Aplica el recargo del plan Ahora 12 y genera 12 cuotas a cobrar.")
    @PostMapping("/financiada")
    public ResponseEntity<VentaResponse> registrarFinanciada(@RequestBody VentaRequest request) {
        VentaResponse venta = ventaService.registrarVentaFinanciada(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(venta);
    }

    // lista ventas; todos los filtros son opcionales y se pueden combinar
    @Operation(summary = "Lista las ventas registradas",
            description = "Los filtros son opcionales y se pueden combinar entre si.")
    @GetMapping
    public List<VentaResponse> listar(
            @Parameter(description = "Fecha inicial del periodo (YYYY-MM-DD)", example = "2026-11-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Fecha final del periodo (YYYY-MM-DD)", example = "2026-11-30")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Identificador del cliente")
            @RequestParam(required = false) UUID clienteId,
            @Parameter(description = "Estado de la venta: ABIERTA o CERRADA", example = "CERRADA")
            @RequestParam(required = false) EstadoVenta estado) {
        return ventaService.listar(desde, hasta, clienteId, estado);
    }
}
