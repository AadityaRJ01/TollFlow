package com.tollflow.tariff;

import com.tollflow.tariff.service.TariffService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TariffServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TariffServiceApplication.class, args);
    }

    @Bean
    ApplicationRunner initializeTariffDefaults(TariffService tariffService) {
        return args -> tariffService.initializeDefaults();
    }
}
