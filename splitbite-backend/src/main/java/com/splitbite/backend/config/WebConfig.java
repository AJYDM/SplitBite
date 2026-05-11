package com.splitbite.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.upload-dir}")
    private String uploadDir;

    @Value("${app.frontend-dist-dir}")
    private String frontendDistDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = Path.of(uploadDir).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
        Path frontendDist = PathResolveUtil.resolveFrontendDist(frontendDistDir);
        String frontendLocation = frontendDist.toUri().toString();
        String frontendAssetsLocation = frontendDist.resolve("assets").toUri().toString();
        registry.addResourceHandler("/assets/**").addResourceLocations(frontendAssetsLocation);
        registry.addResourceHandler("/favicon.svg").addResourceLocations(frontendLocation);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
