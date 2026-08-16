package edu.zstu.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * 配置静态资源映射
     * 让 /uploads/** 路径可以访问本地文件
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将 /uploads/product/** 映射到本地文件目录
        registry.addResourceHandler("/uploads/product/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
}