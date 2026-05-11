package com.splitbite.backend.controller;

import com.splitbite.backend.common.ApiResponse;
import com.splitbite.backend.dto.AiParseRequest;
import com.splitbite.backend.dto.ParsedOrderDTO;
import com.splitbite.backend.service.OrderParseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final OrderParseService orderParseService;

    public AiController(OrderParseService orderParseService) {
        this.orderParseService = orderParseService;
    }

    @PostMapping("/parse")
    public ApiResponse<ParsedOrderDTO> parse(@Valid @RequestBody AiParseRequest request) {
        return ApiResponse.ok(orderParseService.parse(request.ocrText()));
    }
}
