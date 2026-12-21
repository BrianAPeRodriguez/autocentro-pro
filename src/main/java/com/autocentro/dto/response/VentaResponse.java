package com.autocentro.dto.response;

import com.autocentro.entity.EstadoVenta;
import com.autocentro.entity.TipoVenta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VentaResponse {

    private UUID id;
    private String codigoComprobante;
    private LocalDateTime fechaRegistro;
    private UUID clienteId;
    private String clienteNombre;
    private TipoVenta tipoVenta;
    private EstadoVenta estadoVenta;
    private BigDecimal subtotal;
    private BigDecimal total;
    private List<DetalleVentaResponse> detalles = new ArrayList<>();
    private List<CuotaResponse> cuotas = new ArrayList<>();

    public VentaResponse() {

        // Constructor vacio: lo usa el framework para deserializar la respuesta.

    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCodigoComprobante() {
        return codigoComprobante;
    }

    public void setCodigoComprobante(String codigoComprobante) {
        this.codigoComprobante = codigoComprobante;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public TipoVenta getTipoVenta() {
        return tipoVenta;
    }

    public void setTipoVenta(TipoVenta tipoVenta) {
        this.tipoVenta = tipoVenta;
    }

    public EstadoVenta getEstadoVenta() {
        return estadoVenta;
    }

    public void setEstadoVenta(EstadoVenta estadoVenta) {
        this.estadoVenta = estadoVenta;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<DetalleVentaResponse> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleVentaResponse> detalles) {
        this.detalles = detalles;
    }

    public List<CuotaResponse> getCuotas() {
        return cuotas;
    }

    public void setCuotas(List<CuotaResponse> cuotas) {
        this.cuotas = cuotas;
    }
}