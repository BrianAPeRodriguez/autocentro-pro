package com.autocentro.entity.state;

import com.autocentro.entity.Cuota;

public interface EstadoCuotaState {
    void pagar(Cuota cuota);
    void anular(Cuota cuota);
    boolean estaVencida();
    void actualizarPorVencimiento(Cuota cuota);
}
