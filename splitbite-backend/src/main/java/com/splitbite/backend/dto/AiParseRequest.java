package com.splitbite.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AiParseRequest(@NotBlank String ocrText) {
}
