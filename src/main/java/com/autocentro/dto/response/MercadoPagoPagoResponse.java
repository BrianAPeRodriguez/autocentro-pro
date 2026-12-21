package com.autocentro.dto.response;

import java.math.BigDecimal;

// Los nombres en snake_case (unit_price, init_point, etc.) son el contrato de la API de
// Mercado Pago: renombrarlos romperia la integracion con el proveedor.
@SuppressWarnings({"java:S100", "java:S116", "java:S117"})
public class MercadoPagoPagoResponse {

    private String id;
    private String status;
    private String external_reference;
    private BigDecimal transaction_amount;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getExternal_reference() {
        return external_reference;
    }

    public void setExternal_reference(String external_reference) {
        this.external_reference = external_reference;
    }

    public BigDecimal getTransaction_amount() {
        return transaction_amount;
    }

    public void setTransaction_amount(BigDecimal transaction_amount) {
        this.transaction_amount = transaction_amount;
    }
}
