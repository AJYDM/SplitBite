package com.splitbite.backend.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Participant {
    @TableId
    private Long id;
    private Long orderId;
    private String name;
}
