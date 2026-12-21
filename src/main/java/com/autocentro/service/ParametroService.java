package com.autocentro.service;

import java.math.BigDecimal;

public interface ParametroService {

    String TASA_MORA_DIARIA = "mora.tasaDiaria";
    String DIAS_ANTICIPACION = "alerta.diasAnticipacion";
    String DESCUENTO_CONTADO = "venta.descuentoContado";
    String RECARGO_AHORA_12 = "venta.recargoAhora12";

    BigDecimal getDecimal(String clave, BigDecimal porDefecto);

    int getEntero(String clave, int porDefecto);

    void guardar(String clave, String valor, String descripcion);

    void sembrarValoresIniciales();
}
