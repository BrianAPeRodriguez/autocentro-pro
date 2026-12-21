package com.autocentro.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
// Los nombres en snake_case (unit_price, init_point, etc.) son el contrato de la API de
// Mercado Pago: renombrarlos romperia la integracion con el proveedor.
@SuppressWarnings({"java:S100", "java:S116", "java:S117"})
public class MercadoPagoPreferenciaRequest {

    private List<MercadoPagoItemRequest> items = new ArrayList<>();
    private String external_reference;
    private String notification_url;

    public List<MercadoPagoItemRequest> getItems() {
        return items;
    }

    public void setItems(List<MercadoPagoItemRequest> items) {
        this.items = items;
    }

    public String getExternal_reference() {
        return external_reference;
    }

    public void setExternal_reference(String external_reference) {
        this.external_reference = external_reference;
    }

    public String getNotification_url() {
        return notification_url;
    }

    public void setNotification_url(String notification_url) {
        this.notification_url = notification_url;
    }
}
