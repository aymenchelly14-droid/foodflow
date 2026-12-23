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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "plat")
public class Plat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nom;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    // Désactivation logique : un plat indisponible reste visible dans l'historique
    @Column(nullable = false)
    private boolean disponible;

    // Nom du fichier image sur le serveur (null si aucune photo, BF-02)
    @Column(name = "image_nom", length = 100)
    private String imageNom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id", nullable = false)
    private Categorie categorie;

    @ElementCollection
    @CollectionTable(name = "plat_allergene", joinColumns = @JoinColumn(name = "plat_id"))
    @Column(name = "allergene", length = 50)
    private Set<String> allergenes = new HashSet<>();

    // Composition : options et suppléments n'existent que rattachés à leur plat
    @OneToMany(mappedBy = "plat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Option> options = new ArrayList<>();

    @OneToMany(mappedBy = "plat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Supplement> supplements = new ArrayList<>();

    protected Plat() {
        // Constructeur requis par JPA
    }

    public Plat(String nom, String description, BigDecimal prix, Categorie categorie) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.categorie = categorie;
        this.disponible = true;
    }

    public void mettreAJour(String nom, String description, BigDecimal prix,
                            Categorie categorie, Set<String> allergenes) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.categorie = categorie;
        this.allergenes.clear();
        this.allergenes.addAll(allergenes);
    }

    public void changerDisponibilite(boolean disponible) {
        this.disponible = disponible;
    }

    public void changerImage(String imageNom) {
        this.imageNom = imageNom;
    }

    public void viderOptions() {
        options.clear();
    }

    public void ajouterOption(String libelle, BigDecimal prix) {
        options.add(new Option(libelle, prix, this));
    }

    public void viderSupplements() {
        supplements.clear();
    }

    public void ajouterSupplement(String libelle, BigDecimal prix) {
        supplements.add(new Supplement(libelle, prix, this));
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public String getImageNom() {
        return imageNom;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public Set<String> getAllergenes() {
        return allergenes;
    }

    public List<Option> getOptions() {
        return options;
    }

    public List<Supplement> getSupplements() {
        return supplements;
    }
}
