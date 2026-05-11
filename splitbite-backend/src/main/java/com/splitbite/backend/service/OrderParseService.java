package com.splitbite.backend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.splitbite.backend.common.BusinessException;
import com.splitbite.backend.dto.ParsedOrderDTO;
import org.springframework.stereotype.Service;

@Service
public class OrderParseService {
    private final DeepSeekService deepSeekService;
    private final ObjectMapper objectMapper;

    public OrderParseService(DeepSeekService deepSeekService, ObjectMapper objectMapper) {
        this.deepSeekService = deepSeekService;
        this.objectMapper = objectMapper;
    }

    public ParsedOrderDTO parse(String ocrText) {
        String content = deepSeekService.parseOrderToJson(ocrText);
        String json = cleanJson(content);
        try {
            return objectMapper.readValue(json, ParsedOrderDTO.class);
        } catch (Exception ex) {
            throw new BusinessException("AI 结构化结果不是合法订单 JSON：" + ex.getMessage());
        }
    }

    private String cleanJson(String content) {
        String text = content.trim();
        if (text.startsWith("```")) {
            text = text.replaceFirst("^```json", "").replaceFirst("^```", "").replaceFirst("```$", "").trim();
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
