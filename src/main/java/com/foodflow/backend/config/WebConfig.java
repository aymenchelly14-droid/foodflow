package com.foodflow.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/** Expose les photos des plats sous /images/plats/ (lecture publique). */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String dossier;

    public WebConfig(@Value("${foodflow.upload.dossier}") String dossier) {
        this.dossier = dossier;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String base = Path.of(dossier).toAbsolutePath().normalize().toUri().toString();
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        registry.addResourceHandler("/images/plats/**").addResourceLocations(base);
    }
}
