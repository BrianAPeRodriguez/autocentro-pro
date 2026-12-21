package com.autocentro.dto.response;

// Los nombres en snake_case (unit_price, init_point, etc.) son el contrato de la API de
// Mercado Pago: renombrarlos romperia la integracion con el proveedor.
@SuppressWarnings({"java:S100", "java:S116", "java:S117"})
public class MercadoPagoPreferenciaResponse {

    private String id;
    private String init_point;
    private String sandbox_init_point;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInit_point() {
        return init_point;
    }

    public void setInit_point(String init_point) {
        this.init_point = init_point;
    }

    public String getSandbox_init_point() {
        return sandbox_init_point;
    }

    public void setSandbox_init_point(String sandbox_init_point) {
        this.sandbox_init_point = sandbox_init_point;
    }
}
