package com.splitbite.backend.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("`user`")
public class User {
    @TableId
    private Long id;
    private String username;
    private String passwordHash;
    private String nickname;
    private String role;
    private Boolean enabled;
    private LocalDateTime createdAt;
}
