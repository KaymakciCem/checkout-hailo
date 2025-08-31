package com.example.checkouthailo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hailo Checkout API")
                        .version("1.0.0")
                        .description("Supermarket checkout system with cart management, real-time pricing, and special offers")
                        .contact(new Contact()
                                .name("Hailo Checkout Team")
                                .email("support@hailo-checkout.com")));
    }
}
