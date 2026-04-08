package com.fligh_booking_app.main_service.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Travel Booking API")
                        .version("1.0.0")
                        .description("Microservices-based Travel Booking System — " +
                                "Users · Flights · Bookings · Redis Cache · Circuit Breaker")
                        .contact(new Contact()
                                .name("Logesh S")
                                .email("logesh120704@gmail.com")));
    }
}