package com.splitbite.backend.vo;

import java.math.BigDecimal;

public record OrderItemVO(Long id, String itemName, BigDecimal unitPrice, Integer quantity, BigDecimal itemAmount) {
}
