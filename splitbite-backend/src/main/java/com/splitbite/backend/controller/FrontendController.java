package com.splitbite.backend.controller;

import com.splitbite.backend.config.PathResolveUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FrontendController {
    @Value("${app.frontend-dist-dir}")
    private String frontendDistDir;

    @GetMapping(value = {"/", "/login", "/orders", "/orders/{path:^(?!.*\\.).*$}", "/orders/**",
            "/admin", "/admin/{path:^(?!.*\\.).*$}", "/admin/**"})
    public ResponseEntity<Resource> index() {
        Resource resource = new FileSystemResource(PathResolveUtil.resolveFrontendDist(frontendDistDir).resolve("index.html"));
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(resource);
    }
}
