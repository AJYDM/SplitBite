package com.splitbite.backend.vo;

public record OcrTaskVO(Long id, Long orderId, String taskStatus, String errorMessage) {
}
