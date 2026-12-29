package com.tavernquest.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "TavernQuest API",
                version = "1.0.0",
                description = "API para gerenciar aventureiros, missões e recompensas."
        )
)
public class OpenApiConfig {
}