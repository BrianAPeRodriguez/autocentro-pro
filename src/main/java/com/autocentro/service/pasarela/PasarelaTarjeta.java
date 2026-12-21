package com.autocentro.service.pasarela;

import com.autocentro.dto.request.PagoRequest;
import com.autocentro.dto.request.PagoTarjetaRequest;
import com.autocentro.entity.MedioPago;
import com.autocentro.exception.PagoRechazadoException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PasarelaTarjeta implements PasarelaPago {

    private static final String FORMATO_TARJETA = "\\d{16}";
    private static final String FORMATO_CVV = "\\d{3}";

    @Override
    public ResultadoPasarela procesar(PagoRequest request, BigDecimal monto) {
        if (!(request instanceof PagoTarjetaRequest tarjeta)) {
            throw new IllegalArgumentException("La pasarela de tarjeta requiere datos de tarjeta");
        }
        validarMonto(monto);
        validarNumero(tarjeta.getNumeroTarjeta());
        validarCvv(tarjeta.getCvv());

        if (tarjeta.getNumeroTarjeta().endsWith("0")) {
            throw new PagoRechazadoException("La tarjeta fue rechazada");
        }

        return ResultadoPasarela.aprobado(generarCodigoAutorizacion());
    }

    @Override
    public MedioPago getMedioPago() {
        return MedioPago.TARJETA;
    }

    private void validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
    }

    private void validarNumero(String numeroTarjeta) {
        if (numeroTarjeta == null || !numeroTarjeta.matches(FORMATO_TARJETA)) {
            throw new PagoRechazadoException("Numero de tarjeta invalido");
        }
    }

    private void validarCvv(String cvv) {
        if (cvv == null || !cvv.matches(FORMATO_CVV)) {
            throw new PagoRechazadoException("CVV invalido");
        }
    }

    private String generarCodigoAutorizacion() {
        String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "AUT-" + sufijo;
    }
}
