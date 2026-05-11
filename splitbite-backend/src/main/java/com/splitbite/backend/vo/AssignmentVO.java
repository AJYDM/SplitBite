package com.splitbite.backend.vo;

import java.math.BigDecimal;

public record AssignmentVO(Long id, Long itemId, Long participantId, BigDecimal assignedQuantity, BigDecimal assignedAmount) {
}
