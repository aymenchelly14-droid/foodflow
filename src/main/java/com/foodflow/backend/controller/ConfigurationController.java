package com.foodflow.backend.controller;

import com.foodflow.backend.dto.ConfigurationRequest;
import com.foodflow.backend.dto.ConfigurationResponse;
import com.foodflow.backend.service.ConfigurationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gerant/configuration")
public class ConfigurationController {

    private final ConfigurationService configurationService;

    public ConfigurationController(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @GetMapping
    public ConfigurationResponse lire() {
        return configurationService.lire();
    }

    @PutMapping
    public ConfigurationResponse modifier(@Valid @RequestBody ConfigurationRequest requete) {
        return configurationService.modifier(requete);
    }
}
