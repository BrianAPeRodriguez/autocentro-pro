package com.autocentro.service.pago;

import com.autocentro.entity.Dinero;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CuotaCalculada {

    private int numeroCuota;
    private BigDecimal importe;
    private LocalDate fechaVencimiento;

    public CuotaCalculada() {
    }

    public CuotaCalculada(int numeroCuota, BigDecimal importe, LocalDate fechaVencimiento) {
        this.numeroCuota = numeroCuota;
        this.importe = Dinero.normalizar(importe);
        this.fechaVencimiento = fechaVencimiento;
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
        this.importe = Dinero.normalizar(importe);
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }
}
