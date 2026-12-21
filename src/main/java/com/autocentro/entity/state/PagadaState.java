package com.autocentro.entity.state;

import com.autocentro.entity.Cuota;

public class PagadaState implements EstadoCuotaState {

    @Override
    public void pagar(Cuota cuota) {
        throw new IllegalStateException("La cuota ya se encuentra pagada.");
    }

    @Override
    public void anular(Cuota cuota) {
        throw new IllegalStateException("No se puede anular una cuota que ya fue pagada.");
    }

    @Override
    public boolean estaVencida() {
        return false;
    }

    @Override
    public void actualizarPorVencimiento(Cuota cuota) {
        // Las cuotas pagadas no cambian por vencimiento
    }
}