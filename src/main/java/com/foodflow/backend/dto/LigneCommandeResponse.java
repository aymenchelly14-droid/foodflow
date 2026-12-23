package com.foodflow.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record LigneCommandeResponse(
        Long platId,
        String nomPlat,
        BigDecimal prixUnitaire,
        int quantite,
        List<ElementPlatDto> options,
        List<ElementPlatDto> supplements,
        BigDecimal sousTotal
) {
}