package com.autocentro.service;

import com.autocentro.entity.Cuota;
import com.autocentro.service.mail.EnviadorMail;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionMoraService {

    private final EnviadorMail enviadorMail;

    public NotificacionMoraService(EnviadorMail enviadorMail) {
        this.enviadorMail = enviadorMail;
    }

    public void notificarCuotasVencidas(List<Cuota> cuotasVencidas) {
        for (Cuota cuota : cuotasVencidas) {
            if (cuota.getVenta() != null && cuota.getVenta().getCliente() != null) {
                var cliente = cuota.getVenta().getCliente();
                String email = cliente.getEmail();

                if (email != null && !email.isBlank()) {
                    String asunto = "Aviso de Mora - AutoCentro";
                    String cuerpo = "Hola " + cliente.getNombre() + ",\n\n" +
                            "Le informamos que la cuota N° " + cuota.getNumeroCuota() + 
                            " por un monto de $" + cuota.getImporte() + 
                            " se encuentra vencida desde el " + cuota.getFechaVencimiento() + ".\n\n" +
                            "Por favor regularice su situación a la brevedad.";

                    enviadorMail.enviar(email, asunto, cuerpo);
                }
            }
        }
    }
}