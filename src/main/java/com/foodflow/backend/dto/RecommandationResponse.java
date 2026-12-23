package com.foodflow.backend.dto;

import java.util.List;

/**
 * Résultat de la recommandation (BF-06) : lignes prêtes à être remises dans le panier
 * + plats indisponibles signalés (non ajoutés).
 */
public record RecommandationResponse(
        List<LigneCommandeResponse> lignes,
        List<String> platsIndisponibles
) {
}