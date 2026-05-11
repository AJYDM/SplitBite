package com.splitbite.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.file.Path;

@Service
public class OcrService {
    @Value("${ocr.paddle-url:}")
    private String paddleUrl;

    @Value("${app.upload-dir}")
    private String uploadDir;

    public String recognize(String imageUrl) {
        if (paddleUrl == null || paddleUrl.isBlank()) {
            return demoText();
        }
        String relative = imageUrl.replaceFirst("^/uploads/", "");
        Path imagePath = Path.of(uploadDir, relative).toAbsolutePath().normalize();
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(imagePath));
        return RestClient.create(paddleUrl)
                .post()
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(String.class);
    }

    private String demoText() {
        return """
                青春食堂外卖订单
                香辣鸡腿饭 x1 18.00
                番茄牛腩饭 x1 22.00
                柠檬茶 x2 12.00
                菜品小计 52.00
                满减优惠 -8.00
                配送费 4.00
                包装费 3.00
                实付 51.00
                """;
    }
}
