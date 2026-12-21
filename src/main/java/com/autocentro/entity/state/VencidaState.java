package com.autocentro.entity.state;

import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;

public class VencidaState implements EstadoCuotaState {

    @Override
    public void pagar(Cuota cuota) {
        cuota.setEstadoEnum(EstadoCuota.PAGADA);
        cuota.setEstado(new PagadaState());
        cuota.setFechaPago(java.time.LocalDate.now());
    }

    @Override
    public void anular(Cuota cuota) {
        cuota.setEstadoEnum(EstadoCuota.ANULADA);
        cuota.setEstado(new AnuladaState());
    }

    @Override
    public boolean estaVencida() {
        return true;
    }

    @Override
    public void actualizarPorVencimiento(Cuota cuota) {
        // Ya se encuentra vencida
    }
}