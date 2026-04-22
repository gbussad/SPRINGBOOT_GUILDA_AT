package com.guilda.aventureiros.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
            .title("Guilda de Aventureiros")
            .description("API de gestão da Guilda — TP1 (memória) + TP2 (JPA) + TP3 (Redis + Elasticsearch)")
            .version("1.0.0"));
    }
}
