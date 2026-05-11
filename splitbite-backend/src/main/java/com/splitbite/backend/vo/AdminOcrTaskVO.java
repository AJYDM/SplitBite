package com.splitbite.backend.vo;

import java.time.LocalDateTime;

public record AdminOcrTaskVO(
        Long id,
        Long orderId,
        String storeName,
        String taskStatus,
        String errorMessage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
