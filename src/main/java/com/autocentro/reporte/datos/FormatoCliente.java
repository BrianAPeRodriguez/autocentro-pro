package com.autocentro.reporte.datos;

import com.autocentro.entity.Cliente;

final class FormatoCliente {

    private FormatoCliente() {
    }

    static String nombreCompleto(Cliente cliente) {
        if (cliente == null) {
            return "-";
        }
        String nombre = cliente.getNombre() == null ? "" : cliente.getNombre().trim();
        String apellido = cliente.getApellidoRazonSocial() == null
                ? "" : cliente.getApellidoRazonSocial().trim();
        String completo = (nombre + " " + apellido).trim();
        return completo.isEmpty() ? "-" : completo;
    }
}