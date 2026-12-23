package com.foodflow.backend.service;

import com.foodflow.backend.domain.ConfigurationRestaurant;
import com.foodflow.backend.domain.ConfigurationRestaurantEntity;
import com.foodflow.backend.dto.ConfigurationRequest;
import com.foodflow.backend.dto.ConfigurationResponse;
import com.foodflow.backend.exception.ApiException;
import com.foodflow.backend.repository.ConfigurationRestaurantRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ConfigurationService {

    private static final Long IDENTIFIANT = 1L;

    private final ConfigurationRestaurantRepository repository;

    public ConfigurationService(ConfigurationRestaurantRepository repository) {
        this.repository = repository;
    }

    /** Charge la configuration persistée dans le Singleton au démarrage de l'application. */
    @PostConstruct
    public void initialiser() {
        ConfigurationRestaurantEntity entite = repository.findById(IDENTIFIANT)
                .orElseGet(() -> repository.save(new ConfigurationRestaurantEntity(
                        IDENTIFIANT, "09:00-23:00", new BigDecimal("0.19"), "TND")));
        ConfigurationRestaurant.getInstance()
                .mettreAJour(entite.getHoraires(), entite.getTauxTva(), entite.getDevise());
    }

    /** Lecture depuis le Singleton : toujours la configuration active. */
    public ConfigurationResponse lire() {
        ConfigurationRestaurant.Parametres parametres = ConfigurationRestaurant.getInstance().getParametres();
        return new ConfigurationResponse(parametres.horaires(), parametres.tauxTva(), parametres.devise());
    }

    @Transactional
    public ConfigurationResponse modifier(ConfigurationRequest requete) {
        ConfigurationRestaurantEntity entite = repository.findById(IDENTIFIANT)
                .orElseThrow(() -> ApiException.introuvable("Configuration introuvable."));
        entite.mettreAJour(requete.horaires(), requete.tauxTva(), requete.devise());
        // Enregistrement en base, puis mise à jour de l'instance unique (BF-11)
        repository.saveAndFlush(entite);
        ConfigurationRestaurant.getInstance()
                .mettreAJour(requete.horaires(), requete.tauxTva(), requete.devise());
        return lire();
    }
}
