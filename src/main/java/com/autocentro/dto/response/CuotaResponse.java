package com.autocentro.dto.response;

import com.autocentro.entity.EstadoCuota;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CuotaResponse {

    private UUID id;
    private int numeroCuota;
    private BigDecimal importe;
    private LocalDate fechaVencimiento;
    private EstadoCuota estado;
    private long diasMora;
    private BigDecimal mora;
    private BigDecimal importeConMora;

    public CuotaResponse() {

        // Constructor vacio: lo usa el framework para deserializar la respuesta.

    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getNumeroCuota() {
        return numeroCuota;
    }

    public void setNumeroCuota(int numeroCuota) {
        this.numeroCuota = numeroCuota;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public void setImporte(BigDecimal importe) {
        this.importe = importe;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public EstadoCuota getEstado() {
        return estado;
    }

    public void setEstado(EstadoCuota estado) {
        this.estado = estado;
    }

    public long getDiasMora() {
        return diasMora;
    }

    public void setDiasMora(long diasMora) {
        this.diasMora = diasMora;
    }

    public BigDecimal getMora() {
        return mora;
    }

    public void setMora(BigDecimal mora) {
        this.mora = mora;
    }

    public BigDecimal getImporteConMora() {
        return importeConMora;
    }

    public void setImporteConMora(BigDecimal importeConMora) {
        this.importeConMora = importeConMora;
    }
}