package com.autocentro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AutocentroApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutocentroApplication.class, args);
    }
}