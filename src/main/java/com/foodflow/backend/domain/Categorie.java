package com.foodflow.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categorie")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nom;

    // Suppression logique : une catégorie désactivée reste en base
    @Column(nullable = false)
    private boolean active;

    protected Categorie() {
        // Constructeur requis par JPA
    }

    public Categorie(String nom) {
        this.nom = nom;
        this.active = true;
    }

    public void modifierNom(String nom) {
        this.nom = nom;
    }

    public void changerStatut(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public boolean isActive() {
        return active;
    }
}
