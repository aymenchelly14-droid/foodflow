package com.foodflow.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record LigneCommandeRequest(
        @NotNull(message = "Le plat est obligatoire.")
        Long platId,

        @NotNull(message = "La quantité est obligatoire.")
        @Min(value = 1, message = "La quantité doit être au moins 1.")
        Integer quantite,

        @Valid
        List<ElementPlatDto> options,

        @Valid
        List<ElementPlatDto> supplements
) {
}