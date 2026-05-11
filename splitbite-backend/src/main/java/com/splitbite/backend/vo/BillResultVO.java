package com.splitbite.backend.vo;

import java.math.BigDecimal;

public record BillResultVO(
        Long id,
        Long participantId,
        String participantName,
        BigDecimal foodAmount,
        BigDecimal discountShare,
        BigDecimal deliveryShare,
        BigDecimal packageShare,
        BigDecimal payableAmount,
        String copyText
) {
}
