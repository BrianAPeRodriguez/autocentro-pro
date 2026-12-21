package com.autocentro.dto.request;

import com.autocentro.entity.MedioPago;
import jakarta.validation.constraints.NotBlank;

public class PagoBilleteraRequest extends PagoRequest {

    @NotBlank(message = "El token de la billetera es obligatorio")
    private String token;

    public PagoBilleteraRequest() {
    }

    public PagoBilleteraRequest(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    @Override
    public MedioPago getMedioPago() {
        return MedioPago.BILLETERA;
    }
}
