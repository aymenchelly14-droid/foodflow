package com.foodflow.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record PlatRequest(
        @NotBlank(message = "Le nom du plat est obligatoire.")
        @Size(max = 120, message = "Le nom du plat ne doit pas dépasser 120 caractères.")
        String nom,

        @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères.")
        String description,

        @NotNull(message = "Le prix est obligatoire.")
        @DecimalMin(value = "0.00", message = "Le prix ne peut pas être négatif.")
        BigDecimal prix,

        @NotNull(message = "La catégorie est obligatoire.")
        Long categorieId,

        Set<String> allergenes,

        @Valid
        List<ElementPlatDto> options,

        @Valid
        List<ElementPlatDto> supplements
) {
}
