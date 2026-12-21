package com.autocentro.dto.response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EstadoCuentaResponse {

    private UUID clienteId;
    private BigDecimal saldoPendiente;
    private List<CuotaResponse> cuotasPendientes = new ArrayList<>();
    private List<CuotaResponse> cuotasPagadas = new ArrayList<>();
    private List<CuotaResponse> cuotasVencidas = new ArrayList<>();
    private List<VentaResponse> ventas = new ArrayList<>();

    public EstadoCuentaResponse() {

        // Constructor vacio: lo usa el framework para deserializar la respuesta.

    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(BigDecimal saldoPendiente) {
        this.saldoPendiente = saldoPendiente;
    }

    public List<CuotaResponse> getCuotasPendientes() {
        return cuotasPendientes;
    }

    public void setCuotasPendientes(List<CuotaResponse> cuotasPendientes) {
        this.cuotasPendientes = cuotasPendientes;
    }

    public List<CuotaResponse> getCuotasPagadas() {
        return cuotasPagadas;
    }

    public void setCuotasPagadas(List<CuotaResponse> cuotasPagadas) {
        this.cuotasPagadas = cuotasPagadas;
    }

    public List<CuotaResponse> getCuotasVencidas() {
        return cuotasVencidas;
    }

    public void setCuotasVencidas(List<CuotaResponse> cuotasVencidas) {
        this.cuotasVencidas = cuotasVencidas;
    }

    public List<VentaResponse> getVentas() {
        return ventas;
    }

    public void setVentas(List<VentaResponse> ventas) {
        this.ventas = ventas;
    }
}