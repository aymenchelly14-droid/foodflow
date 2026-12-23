package com.foodflow.backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record PlatResponse(
        Long id,
        String nom,
        String description,
        BigDecimal prix,
        boolean disponible,
        Long categorieId,
        String categorieNom,
        Set<String> allergenes,
        List<ElementPlatDto> options,
        List<ElementPlatDto> supplements,
        String imageUrl
) {
}
