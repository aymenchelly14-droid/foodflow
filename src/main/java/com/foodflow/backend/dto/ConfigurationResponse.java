package com.foodflow.backend.dto;

import java.math.BigDecimal;

public record ConfigurationResponse(String horaires, BigDecimal tauxTva, String devise) {
}
