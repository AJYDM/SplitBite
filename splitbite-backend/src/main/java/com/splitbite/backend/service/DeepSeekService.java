package com.splitbite.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.splitbite.backend.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class DeepSeekService {
    private final ObjectMapper objectMapper;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model}")
    private String model;

    @Value("${deepseek.api-key:}")
    private String apiKey;

    public DeepSeekService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String parseOrderToJson(String ocrText) {
        if (apiKey == null || apiKey.isBlank()) {
            return demoJson();
        }
        Map<String, Object> body = Map.of(
                "model", model,
                "temperature", 0.1,
                "messages", List.of(
                        Map.of("role", "system", "content", "你是外卖订单解析助手。只返回合法 JSON，不要输出解释。"),
                        Map.of("role", "user", "content", buildPrompt(ocrText))
                )
        );
        String response = RestClient.create(baseUrl)
                .post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .body(body)
                .retrieve()
                .body(String.class);
        return extractContent(response);
    }

    private String extractContent(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            return root.path("choices").get(0).path("message").path("content").asText();
        } catch (Exception ex) {
            throw new BusinessException("DeepSeek 响应解析失败：" + ex.getMessage());
        }
    }

    private String buildPrompt(String ocrText) {
        return """
                请从以下外卖订单 OCR 文本中提取结构化信息，金额单位为元。
                返回 JSON 字段必须为：
                {
                  "storeName": "店铺名称",
                  "items": [
                    {"itemName": "菜品名", "unitPrice": 18.00, "quantity": 1, "itemAmount": 18.00}
                  ],
                  "totalFoodAmount": 52.00,
                  "discountAmount": 8.00,
                  "deliveryFee": 4.00,
                  "packageFee": 3.00,
                  "actualPayAmount": 51.00
                }
                OCR 文本：
                """ + ocrText;
    }

    private String demoJson() {
        return """
                {
                  "storeName": "青春食堂",
                  "items": [
                    {"itemName": "香辣鸡腿饭", "unitPrice": 18.00, "quantity": 1, "itemAmount": 18.00},
                    {"itemName": "番茄牛腩饭", "unitPrice": 22.00, "quantity": 1, "itemAmount": 22.00},
                    {"itemName": "柠檬茶", "unitPrice": 6.00, "quantity": 2, "itemAmount": 12.00}
                  ],
                  "totalFoodAmount": 52.00,
                  "discountAmount": 8.00,
                  "deliveryFee": 4.00,
                  "packageFee": 3.00,
                  "actualPayAmount": 51.00
                }
                """;
    }
}
