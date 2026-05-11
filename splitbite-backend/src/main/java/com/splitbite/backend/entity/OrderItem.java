package com.splitbite.backend.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItem {
    @TableId
    private Long id;
    private Long orderId;
    private String itemName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal itemAmount;
}
