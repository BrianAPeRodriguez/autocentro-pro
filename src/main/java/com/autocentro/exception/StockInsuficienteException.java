package com.autocentro.exception;

import java.util.ArrayList;
import java.util.List;

public class StockInsuficienteException extends RuntimeException {

    private final List<FaltanteStock> faltantes;

    public StockInsuficienteException(List<FaltanteStock> faltantes) {
        super(armarMensaje(faltantes));
        this.faltantes = faltantes == null ? new ArrayList<>() : faltantes;
    }

    public StockInsuficienteException(String producto, int disponible, int pedido) {
        this(crearLista(new FaltanteStock(producto, disponible, pedido)));
    }

    public List<FaltanteStock> getFaltantes() {
        return faltantes;
    }

    private static List<FaltanteStock> crearLista(FaltanteStock falta) {
        List<FaltanteStock> lista = new ArrayList<>();
        lista.add(falta);
        return lista;
    }

    private static String armarMensaje(List<FaltanteStock> faltantes) {
        if (faltantes == null || faltantes.isEmpty()) {
            return "Stock insuficiente";
        }
        StringBuilder mensaje = new StringBuilder();
        for (FaltanteStock f : faltantes) {
            if (!mensaje.isEmpty()) {
                mensaje.append("; ");
            }
            mensaje.append(f.getMensaje());
        }
        return mensaje.toString();
    }
}