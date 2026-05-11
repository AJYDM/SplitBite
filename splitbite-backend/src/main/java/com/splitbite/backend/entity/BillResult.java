package com.splitbite.backend.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BillResult {
    @TableId
    private Long id;
    private Long orderId;
    private Long participantId;
    private BigDecimal foodAmount;
    private BigDecimal discountShare;
    private BigDecimal deliveryShare;
    private BigDecimal packageShare;
    private BigDecimal payableAmount;
    private String copyText;
    private LocalDateTime createdAt;
}
