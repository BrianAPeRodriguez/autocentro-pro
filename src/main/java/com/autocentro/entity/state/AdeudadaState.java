package com.autocentro.entity.state;

import com.autocentro.entity.Cuota;
import com.autocentro.entity.EstadoCuota;
import java.time.LocalDate;

public class AdeudadaState implements EstadoCuotaState {

    @Override
    public void pagar(Cuota cuota) {
        cuota.setEstadoEnum(EstadoCuota.PAGADA);
        cuota.setEstado(new PagadaState());
        cuota.setFechaPago(LocalDate.now());
    }

    @Override
    public void anular(Cuota cuota) {
        cuota.setEstadoEnum(EstadoCuota.ANULADA);
        cuota.setEstado(new AnuladaState());
    }

    @Override
    public boolean estaVencida() {
        return false;
    }

    @Override
    public void actualizarPorVencimiento(Cuota cuota) {
        if (cuota.getFechaVencimiento() != null && LocalDate.now().isAfter(cuota.getFechaVencimiento())) {
            cuota.setEstadoEnum(EstadoCuota.VENCIDA);
            cuota.setEstado(new VencidaState());
        }
    }
}