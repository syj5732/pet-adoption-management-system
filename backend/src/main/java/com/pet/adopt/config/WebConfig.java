package com.pet.adopt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //匹配去掉 context-path 后的路径 /uploads/**
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(java.nio.file.Path.of(uploadPath).toAbsolutePath().toUri().toString().replaceAll("/?$", "") + "/");
    }
}
