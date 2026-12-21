package com.autocentro.dto.response;

import com.autocentro.entity.MedioPago;

import java.math.BigDecimal;
import java.util.UUID;

public class PagoResponse {

    private UUID ventaId;
    private UUID cuotaId;
    private int numeroCuota;
    private MedioPago medioPago;
    private BigDecimal monto;
    private String codigoAutorizacion;
    private String mensaje;
    private boolean aprobado;

    public PagoResponse() {
    }

    public PagoResponse(MedioPago medioPago, BigDecimal monto, String codigoAutorizacion,
                        String mensaje, boolean aprobado) {
        this.medioPago = medioPago;
        this.monto = monto;
        this.codigoAutorizacion = codigoAutorizacion;
        this.mensaje = mensaje;
        this.aprobado = aprobado;
    }

    public UUID getVentaId() {
        return ventaId;
    }

    public void setVentaId(UUID ventaId) {
        this.ventaId = ventaId;
    }

    public UUID getCuotaId() {
        return cuotaId;
    }

    public void setCuotaId(UUID cuotaId) {
        this.cuotaId = cuotaId;
    }

    public int getNumeroCuota() {
        return numeroCuota;
    }

    public void setNumeroCuota(int numeroCuota) {
        this.numeroCuota = numeroCuota;
    }

    public MedioPago getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(MedioPago medioPago) {
        this.medioPago = medioPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getCodigoAutorizacion() {
        return codigoAutorizacion;
    }

    public void setCodigoAutorizacion(String codigoAutorizacion) {
        this.codigoAutorizacion = codigoAutorizacion;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }
}
