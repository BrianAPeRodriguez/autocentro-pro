package com.autocentro.config;

import com.autocentro.service.ParametroService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class InicializadorParametros implements CommandLineRunner {

    private final ParametroService parametroService;

    public InicializadorParametros(ParametroService parametroService) {
        this.parametroService = parametroService;
    }

    @Override
    public void run(String... args) {
        parametroService.sembrarValoresIniciales();
    }
}