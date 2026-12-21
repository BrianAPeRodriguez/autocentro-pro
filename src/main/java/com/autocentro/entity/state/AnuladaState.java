package com.autocentro.entity.state;

import com.autocentro.entity.Cuota;

public class AnuladaState implements EstadoCuotaState {

    @Override
    public void pagar(Cuota cuota) {
        throw new IllegalStateException("No se puede pagar una cuota anulada.");
    }

    @Override
    public void anular(Cuota cuota) {
        throw new IllegalStateException("La cuota ya está anulada.");
    }

    @Override
    public boolean estaVencida() {
        return false;
    }

    @Override
    public void actualizarPorVencimiento(Cuota cuota) {
        // Las cuotas anuladas no cambian
    }
}