package com.splitbite.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record OrderUpdateRequest(
        String storeName,
        @Valid List<ParsedItemDTO> items,
        @NotNull BigDecimal totalFoodAmount,
        @NotNull BigDecimal discountAmount,
        @NotNull BigDecimal deliveryFee,
        @NotNull BigDecimal packageFee,
        @NotNull BigDecimal actualPayAmount
) {
}
