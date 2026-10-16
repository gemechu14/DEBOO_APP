package com.dxvalley.crowdfunding.security.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class CorsConfig {
    
    @Value("${file.upload.directory:upload}")
    private String uploadDirectory;
    
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOriginPatterns("*") // Allow all origins (works with credentials)
                        .allowedMethods("*") // Allow all HTTP methods
                        .allowedHeaders("*") // Allow all headers
                        .exposedHeaders("*")
                        .allowCredentials(true);
            }
            
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                // Serve uploaded files from the upload directory
                Path uploadPath = Paths.get(uploadDirectory).toAbsolutePath().normalize();
                String uploadPathStr = uploadPath.toUri().toString();
                
                // Log the upload directory path for debugging
                System.out.println("Configuring static resource handler for uploads at: " + uploadPathStr);
                
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations("file:" + uploadPathStr + "/")
                        .setCachePeriod(3600); // Cache for 1 hour
            }
        };
    }
}