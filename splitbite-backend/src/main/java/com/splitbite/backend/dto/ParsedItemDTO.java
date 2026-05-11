package com.splitbite.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ParsedItemDTO(
        @NotBlank String itemName,
        @NotNull BigDecimal unitPrice,
        @NotNull Integer quantity,
        @NotNull BigDecimal itemAmount
) {
}
