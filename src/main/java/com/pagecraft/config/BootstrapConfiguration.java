package com.pagecraft.config;

import com.pagecraft.service.BootstrapService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BootstrapConfiguration {

    @Bean
    public ApplicationRunner bootstrapRunner(
            BootstrapService bootstrapService,
            @Value("${PAGECRAFT_BOOTSTRAP_EMAIL:}") String email,
            @Value("${PAGECRAFT_BOOTSTRAP_PASSWORD:}") String password
    ) {
        return args -> bootstrapService.initialize(email, password);
    }
}
