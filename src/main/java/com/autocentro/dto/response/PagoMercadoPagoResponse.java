package com.autocentro.dto.response;

import com.autocentro.entity.MedioPago;

import java.math.BigDecimal;
import java.util.UUID;

public class PagoMercadoPagoResponse {

    private UUID ventaId;
    private UUID cuotaId;
    private int numeroCuota;
    private MedioPago medioPago;
    private BigDecimal monto;
    private String preferenceId;
    private String initPoint;
    private String sandboxInitPoint;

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

    public String getPreferenceId() {
        return preferenceId;
    }

    public void setPreferenceId(String preferenceId) {
        this.preferenceId = preferenceId;
    }

    public String getInitPoint() {
        return initPoint;
    }

    public void setInitPoint(String initPoint) {
        this.initPoint = initPoint;
    }

    public String getSandboxInitPoint() {
        return sandboxInitPoint;
    }

    public void setSandboxInitPoint(String sandboxInitPoint) {
        this.sandboxInitPoint = sandboxInitPoint;
    }
}
