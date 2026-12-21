package com.autocentro.scheduler;

import com.autocentro.service.CobranzaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CobranzaScheduler {

    private static final Logger log = LoggerFactory.getLogger(CobranzaScheduler.class);

    private final CobranzaService cobranzaService;

    public CobranzaScheduler(CobranzaService cobranzaService) {
        this.cobranzaService = cobranzaService;
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void ejecutarRutinaCobranza() {
        try {
            int marcadas = cobranzaService.marcarCuotasVencidas();
            log.info("CobranzaScheduler - Cuotas marcadas como VENCIDA: {}", marcadas);
        } catch (Exception e) {
            log.error("CobranzaScheduler - Error al marcar cuotas vencidas", e);
        }

        try {
            var proximas = cobranzaService.cuotasProximasAVencer();
            log.info("CobranzaScheduler - Cuotas próximas a vencer: {}", proximas.size());
        } catch (Exception e) {
            log.error("CobranzaScheduler - Error al detectar cuotas próximas a vencer", e);
        }
    }
}
