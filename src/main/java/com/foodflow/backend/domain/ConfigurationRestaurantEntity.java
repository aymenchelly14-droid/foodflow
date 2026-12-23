package com.foodflow.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Persistance de la configuration unique du restaurant (identifiant fixe = 1). */
@Entity
@Table(name = "configuration_restaurant")
public class ConfigurationRestaurantEntity {

    @Id
    private Long id;

    @Column(nullable = false, length = 50)
    private String horaires;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxTva;

    @Column(nullable = false, length = 3)
    private String devise;

    protected ConfigurationRestaurantEntity() {
        // Constructeur requis par JPA
    }

    public ConfigurationRestaurantEntity(Long id, String horaires, BigDecimal tauxTva, String devise) {
        this.id = id;
        this.horaires = horaires;
        this.tauxTva = tauxTva;
        this.devise = devise;
    }

    public void mettreAJour(String horaires, BigDecimal tauxTva, String devise) {
        this.horaires = horaires;
        this.tauxTva = tauxTva;
        this.devise = devise;
    }

    public String getHoraires() {
        return horaires;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public String getDevise() {
        return devise;
    }
}
