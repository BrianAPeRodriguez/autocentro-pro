package com.autocentro.service.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.mail.modo", havingValue = "simulado", matchIfMissing = true)
public class EnviadorMailSimulado implements EnviadorMail {

    private static final Logger log = LoggerFactory.getLogger(EnviadorMailSimulado.class);

    @Override
    public void enviar(String destinatario, String asunto, String cuerpo) {
        log.info("[MAIL SIMULADO] Para: {} | Asunto: {} | Mensaje: {}", destinatario, asunto, cuerpo);
    }
}