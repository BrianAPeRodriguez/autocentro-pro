package com.autocentro.dto.request;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class VentaRequest {

    private UUID clienteId;
    private List<ItemPedidoRequest> items = new ArrayList<>();

    public VentaRequest() {
    }

    public VentaRequest(UUID clienteId, List<ItemPedidoRequest> items) {
        this.clienteId = clienteId;
        this.items = items;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public List<ItemPedidoRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemPedidoRequest> items) {
        this.items = items;
    }
}