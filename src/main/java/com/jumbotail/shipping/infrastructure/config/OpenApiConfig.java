package com.jumbotail.shipping.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shippingEstimatorOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shipping Estimator API")
                        .description("""
                                Production-grade shipping cost estimator for Jumbotail.
                                
                                **Architecture**: Hexagonal (Ports & Adapters) + Strategy Pattern
                                
                                **Transport Mode Selection**:
                                - `AEROPLANE` — ≥ 500 km  @ Rs 1/km/kg
                                - `TRUCK`      — 100–499 km @ Rs 2/km/kg
                                - `MINI_VAN`   — < 100 km   @ Rs 3/km/kg
                                
                                **Delivery Speeds**: `standard` (base + transport) | `express` (+ Rs 1.20/kg surcharge)
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Jumbotail Engineering")
                                .email("engineering@jumbotail.com"))
                        .license(new License().name("MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Dev"),
                        new Server().url("https://shipping-estimator.up.railway.app").description("Production")
                ));
    }
}
