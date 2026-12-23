package com.foodflow.backend.dto;

import com.foodflow.backend.domain.ModePaiement;
import com.foodflow.backend.domain.ModeService;
import com.foodflow.backend.domain.StatutCommande;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CommandeResponse(
        Long id,
        LocalDateTime dateCreation,
        StatutCommande statut,
        ModeService modeService,
        ModePaiement modePaiement,
        BigDecimal totalHt,
        BigDecimal tauxTva,
        BigDecimal totalTtc,
        String devise,
        List<LigneCommandeResponse> lignes
) {
}