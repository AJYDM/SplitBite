package com.splitbite.backend.service;

import com.splitbite.backend.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class FileStorageService {
    @Value("${app.upload-dir}")
    private String uploadDir;

    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        String original = file.getOriginalFilename() == null ? "order.png" : file.getOriginalFilename();
        String suffix = original.contains(".") ? original.substring(original.lastIndexOf(".")) : ".png";
        String datePath = LocalDate.now().toString();
        String filename = UUID.randomUUID() + suffix;
        Path target = Path.of(uploadDir, datePath, filename).toAbsolutePath().normalize();
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
            return "/uploads/" + datePath + "/" + filename;
        } catch (IOException ex) {
            throw new BusinessException("文件保存失败：" + ex.getMessage());
        }
    }
}
