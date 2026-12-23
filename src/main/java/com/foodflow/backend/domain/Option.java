package com.foodflow.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Option d'un plat, par exemple la taille ou la cuisson (BF-02). */
@Entity
@Table(name = "plat_option")
public class Option {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String libelle;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plat_id", nullable = false)
    private Plat plat;

    protected Option() {
        // Constructeur requis par JPA
    }

    public Option(String libelle, BigDecimal prix, Plat plat) {
        this.libelle = libelle;
        this.prix = prix;
        this.plat = plat;
    }

    public String getLibelle() {
        return libelle;
    }

    public BigDecimal getPrix() {
        return prix;
    }
}
