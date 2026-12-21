package com.autocentro.service.pasarela;

import com.autocentro.dto.request.PagoBilleteraRequest;
import com.autocentro.dto.request.PagoRequest;
import com.autocentro.entity.MedioPago;
import com.autocentro.exception.PagoRechazadoException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PasarelaBilletera implements PasarelaPago {

    @Override
    public ResultadoPasarela procesar(PagoRequest request, BigDecimal monto) {
        if (!(request instanceof PagoBilleteraRequest billetera)) {
            throw new IllegalArgumentException("La pasarela de billetera requiere un token");
        }
        validarMonto(monto);
        validarToken(billetera.getToken());

        String token = billetera.getToken();
        if (token.equalsIgnoreCase("RECHAZADO") || token.endsWith("0")) {
            throw new PagoRechazadoException("La billetera rechazo el pago");
        }

        return ResultadoPasarela.aprobado(generarCodigoAutorizacion());
    }

    @Override
    public MedioPago getMedioPago() {
        return MedioPago.BILLETERA;
    }

    private void validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
    }

    private void validarToken(String token) {
        if (token == null || token.isBlank()) {
            throw new PagoRechazadoException("Token de billetera invalido");
        }
    }

    private String generarCodigoAutorizacion() {
        String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "AUT-" + sufijo;
    }
}
