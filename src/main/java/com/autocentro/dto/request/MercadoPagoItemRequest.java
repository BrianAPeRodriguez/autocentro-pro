package com.autocentro.dto.request;

import java.math.BigDecimal;

// Los nombres en snake_case (unit_price, init_point, etc.) son el contrato de la API de
// Mercado Pago: renombrarlos romperia la integracion con el proveedor.
@SuppressWarnings({"java:S100", "java:S116", "java:S117"})
public class MercadoPagoItemRequest {

    private String title;
    private int quantity;
    private BigDecimal unit_price;
    private String currency_id;

    public MercadoPagoItemRequest() {
    }

    public MercadoPagoItemRequest(String title, int quantity, BigDecimal unitPrice, String currencyId) {
        this.title = title;
        this.quantity = quantity;
        this.unit_price = unitPrice;
        this.currency_id = currencyId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnit_price() {
        return unit_price;
    }

    public void setUnit_price(BigDecimal unit_price) {
        this.unit_price = unit_price;
    }

    public String getCurrency_id() {
        return currency_id;
    }

    public void setCurrency_id(String currency_id) {
        this.currency_id = currency_id;
    }
}
