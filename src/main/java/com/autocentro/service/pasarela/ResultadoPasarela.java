package com.autocentro.service.pasarela;

public class ResultadoPasarela {

    private boolean aprobado;
    private String codigoAutorizacion;
    private String mensaje;

    public ResultadoPasarela() {
    }

    public ResultadoPasarela(boolean aprobado, String codigoAutorizacion, String mensaje) {
        this.aprobado = aprobado;
        this.codigoAutorizacion = codigoAutorizacion;
        this.mensaje = mensaje;
    }

    public static ResultadoPasarela aprobado(String codigoAutorizacion) {
        return new ResultadoPasarela(true, codigoAutorizacion, "Pago aprobado");
    }

    public static ResultadoPasarela rechazado(String mensaje) {
        return new ResultadoPasarela(false, null, mensaje);
    }

    public boolean isAprobado() {
        return aprobado;
    }

    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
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
}
