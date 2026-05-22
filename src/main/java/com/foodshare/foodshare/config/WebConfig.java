package com.foodshare.foodshare.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        // path where uploaded images are stored (root folder)
        Path uploadDir = Paths.get("uploads");

        // convert to absolute path so Spring can access it properly
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        // map /uploads/** URL to the actual folder
        // so we can access images in browser without restarting server
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/" + uploadPath + "/");
    }
}