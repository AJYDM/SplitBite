package com.splitbite.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AdminUpdateEnabledRequest(@NotNull Boolean enabled) {
}
