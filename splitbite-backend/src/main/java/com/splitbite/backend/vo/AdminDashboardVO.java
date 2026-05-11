package com.splitbite.backend.vo;

import java.math.BigDecimal;


public record AdminDashboardVO(
        Long userCount,
        Long enabledUserCount,
        Long orderCount,
        Long ocrSuccessCount,
        Long ocrFailedCount,
        Long billCount,
        BigDecimal actualPayTotal
) {
}
