package com.autocentro.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Dinero {

    public static final int ESCALA = 2;
    public static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    private Dinero() {
    }

    public static BigDecimal normalizar(BigDecimal valor) {
        if (valor == null) {
            return null;
        }
        return valor.setScale(ESCALA, REDONDEO);
    }

    public static BigDecimal de(String valor) {
        return normalizar(new BigDecimal(valor));
    }

    public static BigDecimal cero() {
        return BigDecimal.ZERO.setScale(ESCALA, REDONDEO);
    }

    public static BigDecimal multiplicar(BigDecimal precio, int cantidad) {
        return normalizar(precio.multiply(BigDecimal.valueOf(cantidad)));
    }

    public static BigDecimal sumar(BigDecimal a, BigDecimal b) {
        return normalizar(a.add(b));
    }

    public static BigDecimal restar(BigDecimal a, BigDecimal b) {
        return normalizar(a.subtract(b));
    }
}
