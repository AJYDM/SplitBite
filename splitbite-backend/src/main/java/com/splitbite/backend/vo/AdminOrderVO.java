package com.splitbite.backend.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminOrderVO(
        Long id,
        Long userId,
        String username,
        String nickname,
        String storeName,
        BigDecimal totalFoodAmount,
        BigDecimal discountAmount,
        BigDecimal deliveryFee,
        BigDecimal packageFee,
        BigDecimal actualPayAmount,
        String status,
        LocalDateTime createdAt
) {
}
