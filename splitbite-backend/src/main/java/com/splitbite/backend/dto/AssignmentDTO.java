package com.splitbite.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AssignmentDTO(
        @NotNull Long itemId,
        @NotNull Long participantId,
        @NotNull BigDecimal assignedQuantity,
        @NotNull BigDecimal assignedAmount
) {
}
