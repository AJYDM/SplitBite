package com.splitbite.backend.vo;

import java.time.LocalDateTime;

public record AdminUserVO(
        Long id,
        String username,
        String nickname,
        String role,
        Boolean enabled,
        LocalDateTime createdAt
) {
}
