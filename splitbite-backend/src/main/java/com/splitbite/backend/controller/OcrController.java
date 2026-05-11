package com.splitbite.backend.controller;

import com.splitbite.backend.common.ApiResponse;
import com.splitbite.backend.service.OrderService;
import com.splitbite.backend.vo.OcrTaskVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ocr")
public class OcrController {
    private final OrderService orderService;

    public OcrController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/tasks/{taskId}")
    public ApiResponse<OcrTaskVO> getTask(@PathVariable Long taskId) {
        return ApiResponse.ok(orderService.getTask(taskId));
    }
}
