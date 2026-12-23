package com.foodflow.backend.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ConfigurationRequest(
        @NotBlank(message = "Les horaires sont obligatoires.")
        @Size(max = 50, message = "Les horaires ne doivent pas dépasser 50 caractères.")
        String horaires,

        @NotNull(message = "Le taux de TVA est obligatoire.")
        @DecimalMin(value = "0.00", message = "Le taux de TVA ne peut pas être négatif.")
        @DecimalMax(value = "1.00", message = "Le taux de TVA doit être compris entre 0 et 1 (ex. 0.19).")
        BigDecimal tauxTva,

        @NotBlank(message = "La devise est obligatoire.")
        @Size(min = 3, max = 3, message = "La devise doit contenir 3 lettres (ex. TND).")
        String devise
) {
}
