package com.autocentro.dto.request;

import java.util.UUID;

public class ItemPedidoRequest {

    private UUID itemId;
    private int cantidad;

    public ItemPedidoRequest() {
    }

    public ItemPedidoRequest(UUID itemId, int cantidad) {
        this.itemId = itemId;
        this.cantidad = cantidad;
    }

    public UUID getItemId() {
        return itemId;
    }

    public void setItemId(UUID itemId) {
        this.itemId = itemId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}