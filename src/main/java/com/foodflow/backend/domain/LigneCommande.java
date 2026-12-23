package com.foodflow.backend.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Ligne d'une commande. Snapshot du plat (nom, prix unitaire) au moment de la validation.
 * Implémente le pattern Prototype (CO-04) : clone() sert à la recommandation (BF-06).
 */
@Entity
@Table(name = "ligne_commande")
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @Column(name = "plat_id", nullable = false)
    private Long platId;

    @Column(name = "nom_plat", nullable = false, length = 120)
    private String nomPlat;

    @Column(name = "prix_unitaire", nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @Column(nullable = false)
    private int quantite;

    @ElementCollection
    @CollectionTable(name = "ligne_option", joinColumns = @JoinColumn(name = "ligne_id"))
    private List<OptionChoisie> options = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "ligne_supplement", joinColumns = @JoinColumn(name = "ligne_id"))
    private List<SupplementChoisi> supplements = new ArrayList<>();

    protected LigneCommande() {
        // Constructeur requis par JPA
    }

    public LigneCommande(Long platId, String nomPlat, BigDecimal prixUnitaire, int quantite) {
        this.platId = platId;
        this.nomPlat = nomPlat;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
    }

    /** Prototype (CO-04) : copie profonde d'une ligne, indépendante de l'originale. */
    public LigneCommande clone() {
        LigneCommande copie = new LigneCommande(platId, nomPlat, prixUnitaire, quantite);
        options.forEach(o -> copie.options.add(new OptionChoisie(o.getLibelle(), o.getPrix())));
        supplements.forEach(s -> copie.supplements.add(new SupplementChoisi(s.getLibelle(), s.getPrix())));
        return copie;
    }

    void rattacher(Commande commande) {
        this.commande = commande;
    }

    public void ajouterOption(String libelle, BigDecimal prix) {
        options.add(new OptionChoisie(libelle, prix));
    }

    public void ajouterSupplement(String libelle, BigDecimal prix) {
        supplements.add(new SupplementChoisi(libelle, prix));
    }

    /** Prix de la ligne : (prix unitaire + options + suppléments) × quantité. */
    public BigDecimal sousTotal() {
        BigDecimal base = prixUnitaire;
        for (OptionChoisie o : options) {
            base = base.add(o.getPrix());
        }
        for (SupplementChoisi s : supplements) {
            base = base.add(s.getPrix());
        }
        return base.multiply(BigDecimal.valueOf(quantite));
    }

    public Long getId() {
        return id;
    }

    public Long getPlatId() {
        return platId;
    }

    public String getNomPlat() {
        return nomPlat;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public int getQuantite() {
        return quantite;
    }

    public List<OptionChoisie> getOptions() {
        return options;
    }

    public List<SupplementChoisi> getSupplements() {
        return supplements;
    }
}