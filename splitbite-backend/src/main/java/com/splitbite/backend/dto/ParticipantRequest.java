package com.splitbite.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ParticipantRequest(@NotBlank String name) {
}
