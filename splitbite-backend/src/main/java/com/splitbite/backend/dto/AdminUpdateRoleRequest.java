package com.splitbite.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminUpdateRoleRequest(@NotBlank String role) {
}
