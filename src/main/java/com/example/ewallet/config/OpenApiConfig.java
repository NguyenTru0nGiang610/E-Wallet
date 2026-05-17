package com.example.ewallet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI eWalletOpenApi() {
        return new OpenAPI().info(
            new Info()
                .title("Mini E-Wallet API")
                .version("v1")
                .description("Simulated wallet backend with ACID transfers and audit trails.")
        );
    }
}
