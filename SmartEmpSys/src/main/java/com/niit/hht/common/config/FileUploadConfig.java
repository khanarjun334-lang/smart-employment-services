package com.niit.hht.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件上传配置
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Value("${file.access-path}")
    private String accessPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将相对路径转换为绝对路径
        Path currentPath = Paths.get("").toAbsolutePath();
        Path absoluteUploadPath = currentPath.resolve(uploadPath.replace("./", "")).normalize();
        
        // 配置文件访问路径映射
        registry.addResourceHandler(accessPath)
                .addResourceLocations("file:" + absoluteUploadPath.toString() + "/");
        
        System.out.println("静态资源映射: " + accessPath + " -> " + absoluteUploadPath.toString());
    }
}
