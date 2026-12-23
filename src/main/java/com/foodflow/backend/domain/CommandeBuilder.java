package com.foodflow.backend.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Builder de Commande (CO-03).
 * Centralise les invariants métier : au moins une ligne, modes obligatoires,
 * totaux calculés à partir des lignes et de la config (TVA, devise).
 */
public class CommandeBuilder {

    private final Utilisateur client;
    private final ModeService modeService;
    private final ModePaiement modePaiement;
    private final BigDecimal tauxTva;
    private final String devise;
    private final List<LigneCommande> lignes = new ArrayList<>();

    public CommandeBuilder(Utilisateur client, ModeService modeService,
                           ModePaiement modePaiement, BigDecimal tauxTva, String devise) {
        if (client == null) throw new IllegalArgumentException("Le client est obligatoire.");
        if (modeService == null) throw new IllegalArgumentException("Le mode de service est obligatoire.");
        if (modePaiement == null) throw new IllegalArgumentException("Le mode de paiement est obligatoire.");
        if (tauxTva == null) throw new IllegalArgumentException("Le taux de TVA est obligatoire.");
        if (devise == null || devise.isBlank()) throw new IllegalArgumentException("La devise est obligatoire.");
        this.client = client;
        this.modeService = modeService;
        this.modePaiement = modePaiement;
        this.tauxTva = tauxTva;
        this.devise = devise;
    }

    public CommandeBuilder ajouterLigne(LigneCommande ligne) {
        if (ligne == null) throw new IllegalArgumentException("La ligne est obligatoire.");
        lignes.add(ligne);
        return this;
    }

    public Commande build() {
        if (lignes.isEmpty()) {
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne.");
        }

        BigDecimal totalHt = lignes.stream()
                .map(LigneCommande::sousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalTtc = totalHt.multiply(BigDecimal.ONE.add(tauxTva))
                .setScale(2, RoundingMode.HALF_UP);

        Commande commande = new Commande(client, LocalDateTime.now(), modeService, modePaiement,
                totalHt, tauxTva, totalTtc, devise);
        lignes.forEach(commande::ajouterLigne);
        return commande;
    }
}