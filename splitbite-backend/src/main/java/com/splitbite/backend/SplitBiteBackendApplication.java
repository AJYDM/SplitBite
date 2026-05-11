package com.splitbite.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.splitbite.backend.mapper")
public class SplitBiteBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(SplitBiteBackendApplication.class, args);
    }
}
