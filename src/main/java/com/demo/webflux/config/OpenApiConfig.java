package com.demo.webflux.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("WebFlux Demo API")
                        .description("""
                                API REST reactiva con Spring Boot 3 + WebFlux + R2DBC.
                                
                                **Features:**
                                - Endpoints reactivos con Mono y Flux
                                - Streaming en tiempo real con Server-Sent Events (SSE)
                                - Validaciones con Jakarta Validation
                                - Manejo global de errores
                                - DTOs con MapStruct
                                - Base de datos reactiva con R2DBC + H2
                                **SSE Stream:** GET /api/v1/products/stream
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("WebFlux Products Demo")
                                .email("demo@webflux.com"))
                        .license(new License().name("MIT")));
    }
}
