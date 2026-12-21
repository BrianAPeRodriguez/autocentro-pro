package com.autocentro.service.pago;

import com.autocentro.entity.Dinero;

import java.math.BigDecimal;
import java.util.List;

public class ResultadoPago {

    private BigDecimal total;
    private List<CuotaCalculada> cuotas;

    public ResultadoPago() {
    }

    public ResultadoPago(BigDecimal total, List<CuotaCalculada> cuotas) {
        this.total = Dinero.normalizar(total);
        this.cuotas = cuotas;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = Dinero.normalizar(total);
    }

    public List<CuotaCalculada> getCuotas() {
        return cuotas;
    }

    public void setCuotas(List<CuotaCalculada> cuotas) {
        this.cuotas = cuotas;
    }
}
