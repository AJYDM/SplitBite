package com.splitbite.backend.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemAssignment {
    @TableId
    private Long id;
    private Long orderId;
    private Long itemId;
    private Long participantId;
    private BigDecimal assignedQuantity;
    private BigDecimal assignedAmount;
}
