package com.example.cryptoexchange.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Crypto Exchange API")
                        .version("1.0.0")
                        .description("REST API для системы управления криптобиржей. " +
                                "Позволяет управлять пользователями и торговыми заявками.")
                        .contact(new Contact()
                                .name("Илья Половинкин")
                                .email("tvorobushek2@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}