package com.foodflow.backend.dto;

import com.foodflow.backend.domain.ModePaiement;
import com.foodflow.backend.domain.ModeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CommandeRequest(
        @NotNull(message = "Le mode de service est obligatoire.")
        ModeService modeService,

        @NotNull(message = "Le mode de paiement est obligatoire.")
        ModePaiement modePaiement,

        @NotEmpty(message = "La commande doit contenir au moins une ligne.")
        @Valid
        List<LigneCommandeRequest> lignes
) {
}