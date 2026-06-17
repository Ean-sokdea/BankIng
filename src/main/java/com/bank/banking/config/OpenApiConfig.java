package com.bank.banking.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI bankingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Banking REST API")
                        .description("""
                                ## Personal Banking REST API
                                
                                A full-featured banking backend built with Spring Boot 3.
                                
                                ### Features
                                - **Authentication** — JWT-based login, register, token refresh
                                - **Accounts** — Open/close savings, checking, and fixed-deposit accounts
                                - **Transactions** — Deposits, withdrawals, and transfers with atomicity
                                - **Security** — Role-based access (CUSTOMER, TELLER, ADMIN)
                                - **Audit** — Full transaction history with before/after balances
                                
                                ### Authentication
                                1. Call `POST /api/v1/auth/login` to get a JWT access token
                                2. Click **Authorize** and enter `Bearer <token>`
                                3. All protected endpoints are now accessible
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Banking API")
                                .email("dev@banking.com"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local development"),
                        new Server().url("https://api.banking.com").description("Production")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste your JWT access token from /api/v1/auth/login")));
    }
}