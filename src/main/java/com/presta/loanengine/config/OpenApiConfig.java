package com.presta.loanengine.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI loanEngineOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Loan Prepayment Engine API")
                        .description("Core Banking Loan Settlement & Prepayment Engine. " +
                                "Supports partial prepayments with Reduce EMI, Reduce Tenor, " +
                                "and Advance Installments strategies.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Tangazoletu")
                                .url("https://tangazoletu.com"))
                        .license(new License()
                                .name("Technical Assessment")
                                .url("https://tangazoletu.com")));
    }
}
