package com.textil.sistema;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Aplicación principal del Sistema de Automatización de Avances de Producción Textil
 * 
 * @author Grupo 03
 * Universidad de Ibagué - Facultad de Ingeniería
 * Software I - Semestre B 2025
 */
@SpringBootApplication
public class SistemaTextilApplication {

    public static void main(String[] args) {
        SpringApplication.run(SistemaTextilApplication.class, args);
        System.out.println("\n==============================================");
        System.out.println("Sistema Textil - Servidor iniciado");
        System.out.println("URL: http://localhost:8080");
        System.out.println("Swagger UI: http://localhost:8080/swagger-ui.html");
        System.out.println("==============================================\n");
    }
    
    /**
     * Configuración de CORS para permitir peticiones desde el frontend
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("*")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(false)
                    .maxAge(3600);
            }
        };
    }
}