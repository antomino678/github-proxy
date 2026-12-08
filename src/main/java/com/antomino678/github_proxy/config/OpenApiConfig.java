package com.antomino678.github_proxy.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI githubOpenApi() {
        return new OpenAPI().info(new Info()
                .title("GitHub Proxy API")
                .description("Proxy API for GitHub repositories details")
                .version("1.0"));
    }
}