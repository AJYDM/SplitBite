package com.splitbite.backend.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailVO(
        Long id,
        String storeName,
        String rawImageUrl,
        String ocrText,
        BigDecimal totalFoodAmount,
        BigDecimal discountAmount,
        BigDecimal deliveryFee,
        BigDecimal packageFee,
        BigDecimal actualPayAmount,
        String status,
        LocalDateTime createdAt,
        List<OrderItemVO> items,
        List<ParticipantVO> participants,
        List<AssignmentVO> assignments
) {
}
