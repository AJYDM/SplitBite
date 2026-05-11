package com.splitbite.backend.dto;

import jakarta.validation.Valid;

import java.util.List;

public record AssignmentRequest(@Valid List<AssignmentDTO> assignments) {
}
