package com.foodflow.backend.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Commande validée (BF-04). Construite exclusivement via CommandeBuilder (CO-03).
 * Les montants et la configuration (TVA, devise) sont snapshootés à la validation :
 * une modification ultérieure de la carte ou de la config ne change pas une commande passée.
 */
@Entity
@Table(name = "commande")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Utilisateur client;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCommande statut;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_service", nullable = false, length = 20)
    private ModeService modeService;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false, length = 30)
    private ModePaiement modePaiement;

    @Column(name = "total_ht", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalHt;

    @Column(name = "taux_tva", nullable = false, precision = 5, scale = 4)
    private BigDecimal tauxTva;

    @Column(name = "total_ttc", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalTtc;

    @Column(nullable = false, length = 3)
    private String devise;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();

    protected Commande() {
        // Constructeur requis par JPA
    }

    /** Réservé au CommandeBuilder. */
    Commande(Utilisateur client, LocalDateTime dateCreation, ModeService modeService,
             ModePaiement modePaiement, BigDecimal totalHt, BigDecimal tauxTva,
             BigDecimal totalTtc, String devise) {
        this.client = client;
        this.dateCreation = dateCreation;
        this.statut = StatutCommande.RECUE;
        this.modeService = modeService;
        this.modePaiement = modePaiement;
        this.totalHt = totalHt;
        this.tauxTva = tauxTva;
        this.totalTtc = totalTtc;
        this.devise = devise;
    }

    void ajouterLigne(LigneCommande ligne) {
        lignes.add(ligne);
        ligne.rattacher(this);
    }

    public Long getId() {
        return id;
    }

    public Utilisateur getClient() {
        return client;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public ModeService getModeService() {
        return modeService;
    }

    public ModePaiement getModePaiement() {
        return modePaiement;
    }

    public BigDecimal getTotalHt() {
        return totalHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public BigDecimal getTotalTtc() {
        return totalTtc;
    }

    public String getDevise() {
        return devise;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }
}