package com.autocentro.dto.request;

import com.autocentro.entity.MedioPago;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class PagoTarjetaRequest extends PagoRequest {

    @NotBlank(message = "El numero de tarjeta es obligatorio")
    @Pattern(regexp = "\\d{16}", message = "El numero de tarjeta debe tener 16 digitos")
    private String numeroTarjeta;

    private String titular;
    private String fechaVencimiento;

    @NotBlank(message = "El CVV es obligatorio")
    @Pattern(regexp = "\\d{3}", message = "El CVV debe tener 3 digitos")
    private String cvv;

    public PagoTarjetaRequest() {
    }

    public PagoTarjetaRequest(String numeroTarjeta, String titular, String fechaVencimiento, String cvv) {
        this.numeroTarjeta = numeroTarjeta;
        this.titular = titular;
        this.fechaVencimiento = fechaVencimiento;
        this.cvv = cvv;
    }

    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    public void setNumeroTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    @Override
    public MedioPago getMedioPago() {
        return MedioPago.TARJETA;
    }
}
