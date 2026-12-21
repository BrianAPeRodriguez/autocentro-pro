package com.autocentro.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiAutocentro() {
        return new OpenAPI().info(new Info()
                .title("API Autocentro")
                .description("API REST del centro de servicios automotrices Autocentro: clientes, ventas, "
                        + "cobros con Mercado Pago, reportes exportables en PDF y Excel "
                        + "y webhooks de notificacion de pagos.")
                .version("1.0.0")
                .contact(new Contact().name("Grupo 20 - POO 2026"))
                .license(new License().name("Uso academico")));
    }
}
