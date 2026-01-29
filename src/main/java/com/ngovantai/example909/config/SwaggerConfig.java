package com.ngovantai.example909.config;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

        @Bean
        public OpenAPI coffeeShopOpenAPI() {
                return new OpenAPI()
                                .info(new Info()
                                                .title("Coffee Shop Management API")
                                                .description("API documentation for Mid-term Project")
                                                .version("1.0.0")
                                                .contact(new Contact()
                                                                .name("Your Name")
                                                                .email("your.email@example.com"))
                                                .license(new License()
                                                                .name("MIT License")
                                                                .url("https://opensource.org/licenses/MIT")))
                                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement()
                                                .addList("Bearer Authentication"))
                                .components(new io.swagger.v3.oas.models.Components()
                                                .addSecuritySchemes("Bearer Authentication",
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")));
        }
}

// OOP BillService.java + BillServiceImpl.java Code structure
// Unit Test src/test/java/ folder mvn test
// Security WebSecurityConfig.java + JwtAuthFilter.java JWT token flow

// OOP Principles Code trong service, entity
// HATEOAS OrderHateoasController
// Security JWT + Role-based auth