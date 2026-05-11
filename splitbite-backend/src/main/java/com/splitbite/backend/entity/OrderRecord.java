package com.splitbite.backend.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderRecord {
    @TableId
    private Long id;
    private Long userId;
    private String storeName;
    private String rawImageUrl;
    private String ocrText;
    private BigDecimal totalFoodAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal packageFee;
    private BigDecimal actualPayAmount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
