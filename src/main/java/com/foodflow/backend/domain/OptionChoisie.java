package com.foodflow.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/** Option retenue sur une ligne de commande (snapshot du libellé et du prix). */
@Embeddable
public class OptionChoisie {

    @Column(nullable = false, length = 100)
    private String libelle;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    protected OptionChoisie() {
        // Constructeur requis par JPA
    }

    public OptionChoisie(String libelle, BigDecimal prix) {
        this.libelle = libelle;
        this.prix = prix;
    }

    public String getLibelle() {
        return libelle;
    }

    public BigDecimal getPrix() {
        return prix;
    }
}